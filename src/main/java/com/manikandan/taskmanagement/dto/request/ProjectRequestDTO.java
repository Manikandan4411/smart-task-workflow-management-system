package com.manikandan.taskmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProjectRequestDTO(

        @NotBlank(message = "Project name is required")
        @Size(
                min = 3,
                max = 150,
                message = "Project name must contain between 3 and 150 characters"
        )
        String name,

        @NotBlank(message = "Project description is required")
        @Size(
                max = 2000,
                message = "Project description cannot exceed 2000 characters"
        )
        String description,

        @NotNull(message = "Project creator ID is required")
        @Positive(message = "Creator ID must be positive")
        Long createdById

) {
}