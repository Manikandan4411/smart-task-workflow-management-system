package com.manikandan.taskmanagement.dto.request;

import com.manikandan.taskmanagement.enums.TaskPriority;
import com.manikandan.taskmanagement.enums.TaskStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequestDTO(

        @NotBlank(message = "Task title is required")
        @Size(
                min = 3,
                max = 200,
                message = "Task title must contain between 3 and 200 characters"
        )
        String title,

        @Size(
                max = 3000,
                message = "Task description cannot exceed 3000 characters"
        )
        String description,

        @NotNull(message = "Task priority is required")
        TaskPriority priority,

        @NotNull(message = "Task status is required")
        TaskStatus status,

        LocalDate dueDate,

        @Positive(message = "Assigned user ID must be positive")
        Long assignedToId,

        @NotNull(message = "Project ID is required")
        @Positive(message = "Project ID must be positive")
        Long projectId,

        @NotNull(message = "Task creator ID is required")
        @Positive(message = "Creator ID must be positive")
        Long createdById

) {
}