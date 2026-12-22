package com.manikandan.taskmanagement.dto.response;

import com.manikandan.taskmanagement.enums.TaskPriority;
import com.manikandan.taskmanagement.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponseDTO(

        Long id,

        String title,

        String description,

        TaskPriority priority,

        TaskStatus status,

        LocalDate dueDate,

        Long assignedToId,

        String assignedToName,

        Long projectId,

        String projectName,

        Long createdById,

        String createdByName,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}