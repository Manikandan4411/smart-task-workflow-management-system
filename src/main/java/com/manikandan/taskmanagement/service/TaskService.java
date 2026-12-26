package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.TaskRequestDTO;
import com.manikandan.taskmanagement.dto.response.TaskResponseDTO;
import com.manikandan.taskmanagement.entity.Project;
import com.manikandan.taskmanagement.entity.Task;
import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.enums.Role;
import com.manikandan.taskmanagement.exception.ResourceConflictException;
import com.manikandan.taskmanagement.exception.ResourceNotFoundException;
import com.manikandan.taskmanagement.mapper.TaskMapper;
import com.manikandan.taskmanagement.repository.ProjectRepository;
import com.manikandan.taskmanagement.repository.TaskRepository;
import com.manikandan.taskmanagement.repository.UserRepository;
import com.manikandan.taskmanagement.security.CurrentUserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final CurrentUserService currentUserService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskMapper taskMapper,
            CurrentUserService currentUserService
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
        this.currentUserService = currentUserService;
    }

    // ==========================================
    // CREATE TASK
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public TaskResponseDTO createTask(
            TaskRequestDTO request
    ) {

        User currentUser = currentUserService.getCurrentUser();

        if (request.createdById() != null
                && !request.createdById().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "Task creator must be the authenticated user"
            );
        }

        Project project = findProjectById(request.projectId());

        validateProjectManagementAccess(project);

        User assignedUser =
                findAssignedUser(request.assignedToId());

        if (assignedUser != null && !assignedUser.isActive()) {

            throw new IllegalArgumentException(
                    "Cannot assign task to an inactive user"
            );
        }

        Task task = taskMapper.toEntity(
                request,
                assignedUser,
                project,
                currentUser
        );

        task.setCreatedBy(currentUser);

        Task savedTask =
                taskRepository.saveAndFlush(task);

        return taskMapper.toResponseDTO(savedTask);
    }

    // ==========================================
    // GET ALL TASKS
    // ==========================================

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public Page<TaskResponseDTO> getAllTasks(
            Pageable pageable
    ) {

        User currentUser = currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {

            return taskRepository.findAll(pageable)
                    .map(taskMapper::toResponseDTO);
        }

        if (currentUser.getRole() == Role.MANAGER) {

            return taskRepository
                    .findByProjectCreatedById(
                            currentUser.getId(),
                            pageable
                    )
                    .map(taskMapper::toResponseDTO);
        }

        return taskRepository
                .findByAssignedToId(
                        currentUser.getId(),
                        pageable
                )
                .map(taskMapper::toResponseDTO);
    }

    // ==========================================
    // GET TASK BY ID
    // ==========================================

    @PreAuthorize("isAuthenticated()")
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {

        Task task = findTaskById(id);

        validateTaskViewAccess(task);

        return taskMapper.toResponseDTO(task);
    }

    // ==========================================
    // UPDATE TASK
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public TaskResponseDTO updateTask(
            Long id,
            TaskRequestDTO request
    ) {

        Task existingTask = findTaskById(id);

        validateProjectManagementAccess(
                existingTask.getProject()
        );

        Long originalCreatorId =
                existingTask.getCreatedBy().getId();

        if (request.createdById() != null
                && !originalCreatorId.equals(request.createdById())) {

            throw new ResourceConflictException(
                    "Task creator cannot be changed"
            );
        }

        Project project = findProjectById(request.projectId());

        validateProjectManagementAccess(project);

        // Preserve assignment and workflow state.
        User originalAssignedUser = existingTask.getAssignedTo();
        var originalStatus = existingTask.getStatus();
        var originalPriority = existingTask.getPriority();

        taskMapper.updateEntity(
                existingTask,
                request,
                originalAssignedUser,
                project
        );

        existingTask.setAssignedTo(originalAssignedUser);
        existingTask.setStatus(originalStatus);
        existingTask.setPriority(originalPriority);

        Task updatedTask =
                taskRepository.saveAndFlush(existingTask);

        return taskMapper.toResponseDTO(updatedTask);
    }

    // ==========================================
    // DELETE TASK
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public void deleteTask(Long id) {

        Task task = findTaskById(id);

        validateProjectManagementAccess(task.getProject());

        taskRepository.delete(task);
        taskRepository.flush();
    }

    // ==========================================
    // TASK VIEW ACCESS
    // ==========================================

    private void validateTaskViewAccess(Task task) {

        User currentUser = currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.MANAGER
                && task.getProject().getCreatedBy() != null
                && task.getProject().getCreatedBy().getId()
                        .equals(currentUser.getId())) {

            return;
        }

        if (currentUser.getRole() == Role.TEAM_MEMBER
                && task.getAssignedTo() != null
                && task.getAssignedTo().getId()
                        .equals(currentUser.getId())) {

            return;
        }

        throw new AccessDeniedException(
                "You are not authorized to view this task"
        );
    }

    // ==========================================
    // PROJECT MANAGEMENT ACCESS
    // ==========================================

    private void validateProjectManagementAccess(Project project) {

        User currentUser = currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.MANAGER
                && project.getCreatedBy() != null
                && project.getCreatedBy().getId()
                        .equals(currentUser.getId())) {

            return;
        }

        throw new AccessDeniedException(
                "You are not authorized to manage this project"
        );
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Task findTaskById(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );
    }

    private Project findProjectById(Long id) {

        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found with ID: " + id
                        )
                );
    }

    private User findAssignedUser(Long assignedToId) {

        if (assignedToId == null) {
            return null;
        }

        return userRepository.findById(assignedToId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + assignedToId
                        )
                );
    }
}