package com.manikandan.taskmanagement.mapper;

import com.manikandan.taskmanagement.dto.request.UserRequestDTO;
import com.manikandan.taskmanagement.dto.response.UserResponseDTO;
import com.manikandan.taskmanagement.entity.User;

import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // ==========================================
    // REQUEST DTO TO ENTITY
    // ==========================================

    public User toEntity(UserRequestDTO request) {

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());

        // Role assignment is allowed during
        // administrative user creation only.
        user.setRole(request.role());

        // New users are active by default.
        user.setActive(true);

        // Password is not mapped here.
        // Password hashing is handled by AuthService.

        return user;
    }

    // ==========================================
    // ENTITY TO RESPONSE DTO
    // ==========================================

    public UserResponseDTO toResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    // ==========================================
    // UPDATE EXISTING USER
    // ==========================================

    public void updateEntity(
            User user,
            UserRequestDTO request
    ) {

        // Update permitted fields only.
        user.setName(request.name());
        user.setEmail(request.email());

        // SECURITY:
        // Do not modify role, password or active status.

        // Role changes require administrator authorization.
        // Password changes require a dedicated secure flow.
        // Account activation requires an authorized operation.
    }
}