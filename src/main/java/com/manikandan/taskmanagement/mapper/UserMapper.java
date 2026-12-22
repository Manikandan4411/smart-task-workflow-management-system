package com.manikandan.taskmanagement.mapper;

import com.manikandan.taskmanagement.dto.request.UserRequestDTO;
import com.manikandan.taskmanagement.dto.response.UserResponseDTO;
import com.manikandan.taskmanagement.entity.User;

import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Convert Request DTO to Entity
    public User toEntity(UserRequestDTO request) {

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());

        user.setActive(true);

        return user;
    }

    // Convert Entity to Response DTO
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

    // Update Existing Entity
    public void updateEntity(
            User user,
            UserRequestDTO request
    ) {

        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());

    }
}
