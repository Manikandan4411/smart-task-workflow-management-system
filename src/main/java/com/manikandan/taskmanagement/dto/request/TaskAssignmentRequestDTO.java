package com.manikandan.taskmanagement.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TaskAssignmentRequestDTO(

        @NotNull(message = "Assigned user ID is required")
        @Positive(message = "Assigned user ID must be positive")
        Long assignedToUserId

) {
}