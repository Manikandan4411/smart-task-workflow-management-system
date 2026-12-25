package com.manikandan.taskmanagement.dto.response;

import com.manikandan.taskmanagement.enums.Role;

public record AuthResponseDTO(

        Long userId,

        String name,

        String email,

        Role role,

        boolean active,

        String token,

        String tokenType

) {
}