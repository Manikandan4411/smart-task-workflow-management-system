package com.manikandan.taskmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DeadlineUpdateRequestDTO(

        @NotNull(message = "Due date is required")
        LocalDate dueDate

) {
}