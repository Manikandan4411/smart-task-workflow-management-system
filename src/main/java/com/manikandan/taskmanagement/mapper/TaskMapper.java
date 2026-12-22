package com.manikandan.taskmanagement.mapper;

import com.manikandan.taskmanagement.dto.request.TaskRequestDTO;
import com.manikandan.taskmanagement.dto.response.TaskResponseDTO;

import com.manikandan.taskmanagement.entity.Task;
import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.entity.Project;

import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    // Convert Request DTO to Entity
    public Task toEntity(
            TaskRequestDTO request,
            User assignedTo,
            Project project,
            User createdBy
    ) {

        Task task = new Task();

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setStatus(request.status());
        task.setDueDate(request.dueDate());

        task.setAssignedTo(assignedTo);
        task.setProject(project);
        task.setCreatedBy(createdBy);

        return task;
    }

    // Convert Entity to Response DTO
    public TaskResponseDTO toResponseDTO(Task task) {

        User assignedUser = task.getAssignedTo();
        Project project = task.getProject();
        User creator = task.getCreatedBy();

        Long assignedToId = null;
        String assignedToName = null;

        // Handle unassigned tasks
        if (assignedUser != null) {
            assignedToId = assignedUser.getId();
            assignedToName = assignedUser.getName();
        }

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getStatus(),
                task.getDueDate(),
                assignedToId,
                assignedToName,
                project.getId(),
                project.getName(),
                creator.getId(),
                creator.getName(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    // Update Existing Task Entity
    public void updateEntity(
            Task task,
            TaskRequestDTO request,
            User assignedTo,
            Project project
    ) {

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setStatus(request.status());
        task.setDueDate(request.dueDate());

        task.setAssignedTo(assignedTo);
        task.setProject(project);
    }
}