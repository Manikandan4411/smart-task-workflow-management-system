package com.manikandan.taskmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record UserStatusRequestDTO(

        @NotNull(message = "Active status is required")
        Boolean active

) {
}