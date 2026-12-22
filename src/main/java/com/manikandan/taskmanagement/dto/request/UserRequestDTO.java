package com.manikandan.taskmanagement.dto.request;

import com.manikandan.taskmanagement.enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

        @NotBlank(message = "User name is required")
        @Size(
                min = 2,
                max = 100,
                message = "User name must contain between 2 and 100 characters"
        )
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        @Size(
                max = 255,
                message = "Email cannot exceed 255 characters"
        )
        String email,

        @NotNull(message = "User role is required")
        Role role

) {
}