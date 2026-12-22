package com.manikandan.taskmanagement.dto.response;

import com.manikandan.taskmanagement.enums.Role;

import java.time.LocalDateTime;

public record UserResponseDTO(

        Long id,

        String name,

        String email,

        Role role,

        boolean active,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}