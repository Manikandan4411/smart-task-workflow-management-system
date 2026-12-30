package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.TaskRequestDTO;
import com.manikandan.taskmanagement.dto.request.DeadlineUpdateRequestDTO;
import com.manikandan.taskmanagement.dto.request.TaskAssignmentRequestDTO;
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

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manikandan.taskmanagement.dto.request.DeadlineUpdateRequestDTO;

import com.manikandan.taskmanagement.dto.request.TaskPriorityUpdateDTO;
import com.manikandan.taskmanagement.enums.TaskPriority;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;
    private final CurrentUserService currentUserService;
    private final DeadlineValidationService deadlineValidationService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskMapper taskMapper,
            CurrentUserService currentUserService,
            DeadlineValidationService deadlineValidationService
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
        this.currentUserService = currentUserService;
        this.deadlineValidationService = deadlineValidationService;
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

        User assignedUser = findAssignedUser(
                request.assignedToId()
        );

        

        deadlineValidationService.validateNewDeadline(
        request.dueDate()
        );

        Task task = taskMapper.toEntity(
        request,
        assignedUser,
        project,
        currentUser
);

LocalDate creationDate =
        deadlineValidationService.getCurrentDate();

deadlineValidationService.validateDeadlineUpdate(
        task.getDueDate(),
        creationDate
);


        task.setCreatedBy(currentUser);

        Task savedTask = taskRepository.saveAndFlush(task);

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

        Project project = findProjectById(
                request.projectId()
        );

        validateProjectManagementAccess(project);

        User originalAssignedUser =
                existingTask.getAssignedTo();

        var originalStatus = existingTask.getStatus();
        var originalPriority = existingTask.getPriority();

        LocalDate creationDate =
        existingTask.getCreatedAt()
                .toLocalDate();

deadlineValidationService.validateDeadlineUpdate(
        existingTask.getDueDate(),
        creationDate
);

        taskMapper.updateEntity(
                existingTask,
                request,
                originalAssignedUser,
                project
        );

        // Prevent general updates from bypassing
        // assignment and workflow restrictions.

        existingTask.setAssignedTo(originalAssignedUser);
        existingTask.setStatus(originalStatus);
        existingTask.setPriority(originalPriority);

        Task updatedTask =
                taskRepository.saveAndFlush(existingTask);

        return taskMapper.toResponseDTO(updatedTask);
    }


    // ==========================================
// UPDATE TASK DEADLINE
// ==========================================

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@Transactional
public TaskResponseDTO updateTaskDeadline(
        Long taskId,
        DeadlineUpdateRequestDTO request
) {

    Task task = findTaskById(taskId);

    validateProjectManagementAccess(
            task.getProject()
    );

    LocalDate creationDate =
            task.getCreatedAt().toLocalDate();

    deadlineValidationService.validateDeadlineUpdate(
            request.dueDate(),
            creationDate
    );

    task.setDueDate(request.dueDate());

    Task updatedTask =
            taskRepository.saveAndFlush(task);

    return taskMapper.toResponseDTO(updatedTask);
}


// ==========================================
// UPDATE TASK PRIORITY
// ==========================================

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@Transactional
public TaskResponseDTO updateTaskPriority(
        Long taskId,
        TaskPriorityUpdateDTO request
) {

    // Step 1: Validate request
    if (request == null || request.priority() == null) {

        throw new IllegalArgumentException(
                "Task priority is required"
        );
    }

    // Step 2: Find existing task
    Task task = findTaskById(taskId);

    // Step 3: Verify project authorization
    validateProjectManagementAccess(
            task.getProject()
    );

    // Step 4: Store previous priority
    TaskPriority previousPriority = task.getPriority();

    // Step 5: Check whether priority is unchanged
    if (previousPriority == request.priority()) {

        throw new ResourceConflictException(
                "Task already has priority: "
                        + request.priority()
        );
    }

    // Step 6: Update priority
    task.setPriority(request.priority());

    // Step 7: Save updated task
    Task updatedTask =
            taskRepository.saveAndFlush(task);

    // Step 8: Return response
    return taskMapper.toResponseDTO(updatedTask);
}

    // ==========================================
    // ASSIGN / REASSIGN TASK
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public TaskResponseDTO assignTask(
            Long taskId,
            TaskAssignmentRequestDTO request
    ) {

        if (request == null
                || request.assignedToUserId() == null
                || request.assignedToUserId() <= 0) {

            throw new IllegalArgumentException(
                    "A valid assigned user ID is required"
            );
        }

        Task task = findTaskById(taskId);

        Project project = task.getProject();

        if (project == null) {

            throw new ResourceConflictException(
                    "Task does not belong to a valid project"
            );
        }

        validateProjectManagementAccess(project);

        User assignedUser = findAssignedUser(
                request.assignedToUserId()
        );

        User previousAssignedUser = task.getAssignedTo();

        // Reject redundant assignment.
        if (previousAssignedUser != null
                && previousAssignedUser.getId()
                        .equals(assignedUser.getId())) {

            throw new ResourceConflictException(
                    "Task is already assigned to this user"
            );
        }

        // Assign or reassign.
        task.setAssignedTo(assignedUser);

        Task updatedTask =
                taskRepository.saveAndFlush(task);

        return taskMapper.toResponseDTO(updatedTask);
    }

    // ==========================================
    // DELETE TASK
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public void deleteTask(Long id) {

        Task task = findTaskById(id);

        validateProjectManagementAccess(
                task.getProject()
        );

        taskRepository.delete(task);
        taskRepository.flush();
    }

    // ==========================================
    // TASK VIEW AUTHORIZATION
    // ==========================================

    private void validateTaskViewAccess(Task task) {

        User currentUser =
                currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.MANAGER
                && task.getProject() != null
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
    // PROJECT MANAGEMENT AUTHORIZATION
    // ==========================================

    private void validateProjectManagementAccess(
            Project project
    ) {

        User currentUser =
                currentUserService.getCurrentUser();

        if (project == null) {

            throw new ResourceConflictException(
                    "Task project is invalid"
            );
        }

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
    // FIND TASK
    // ==========================================

    private Task findTaskById(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );
    }

    // ==========================================
    // FIND PROJECT
    // ==========================================

    private Project findProjectById(Long id) {

        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found with ID: " + id
                        )
                );
    }

    // ==========================================
    // FIND ASSIGNED USER
    // ==========================================

    private User findAssignedUser(Long assignedToId) {

        if (assignedToId == null) {
            return null;
        }

        User user = userRepository.findById(assignedToId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Assigned user not found with ID: "
                                        + assignedToId
                        )
                );

        if (!user.isActive()) {

            throw new IllegalArgumentException(
                    "Cannot assign task to an inactive user"
            );
        }

        return user;
    }
}