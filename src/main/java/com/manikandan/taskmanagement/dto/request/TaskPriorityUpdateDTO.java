package com.manikandan.taskmanagement.dto.request;

import com.manikandan.taskmanagement.enums.TaskPriority;

import jakarta.validation.constraints.NotNull;

public record TaskPriorityUpdateDTO(

        @NotNull(message = "Task priority is required")
        TaskPriority priority

) {
}