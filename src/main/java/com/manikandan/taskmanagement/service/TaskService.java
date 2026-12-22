package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.TaskRequestDTO;
import com.manikandan.taskmanagement.dto.response.TaskResponseDTO;

import com.manikandan.taskmanagement.entity.Project;
import com.manikandan.taskmanagement.entity.Task;
import com.manikandan.taskmanagement.entity.User;

import com.manikandan.taskmanagement.exception.ResourceConflictException;
import com.manikandan.taskmanagement.exception.ResourceNotFoundException;

import com.manikandan.taskmanagement.mapper.TaskMapper;

import com.manikandan.taskmanagement.repository.ProjectRepository;
import com.manikandan.taskmanagement.repository.TaskRepository;
import com.manikandan.taskmanagement.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskMapper taskMapper
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskMapper = taskMapper;
    }

    // ==========================================
    // CREATE TASK
    // ==========================================

    @Transactional
    public TaskResponseDTO createTask(
            TaskRequestDTO request
    ) {

        Project project = findProjectById(request.projectId());

        User creator = findUserById(request.createdById());

        User assignedUser = findAssignedUser(
                request.assignedToId()
        );

        Task task = taskMapper.toEntity(
                request,
                assignedUser,
                project,
                creator
        );

        Task savedTask = taskRepository.saveAndFlush(task);

        return taskMapper.toResponseDTO(savedTask);
    }

    // ==========================================
    // GET ALL TASKS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<TaskResponseDTO> getAllTasks(
            Pageable pageable
    ) {

        return taskRepository.findAll(pageable)
                .map(taskMapper::toResponseDTO);
    }

    // ==========================================
    // GET TASK BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {

        Task task = findTaskById(id);

        return taskMapper.toResponseDTO(task);
    }

    // ==========================================
    // UPDATE TASK
    // ==========================================

    @Transactional
    public TaskResponseDTO updateTask(
            Long id,
            TaskRequestDTO request
    ) {

        Task existingTask = findTaskById(id);

        Long originalCreatorId =
                existingTask.getCreatedBy().getId();

        if (!originalCreatorId.equals(request.createdById())) {

            throw new ResourceConflictException(
                    "Task creator cannot be changed"
            );
        }

        Project project = findProjectById(request.projectId());

        User assignedUser = findAssignedUser(
                request.assignedToId()
        );

        taskMapper.updateEntity(
                existingTask,
                request,
                assignedUser,
                project
        );

        Task updatedTask =
                taskRepository.saveAndFlush(existingTask);

        return taskMapper.toResponseDTO(updatedTask);
    }

    // ==========================================
    // DELETE TASK
    // ==========================================

    @Transactional
    public void deleteTask(Long id) {

        Task task = findTaskById(id);

        taskRepository.delete(task);

        taskRepository.flush();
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

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }

    private User findAssignedUser(Long assignedToId) {

        if (assignedToId == null) {
            return null;
        }

        return findUserById(assignedToId);
    }
}