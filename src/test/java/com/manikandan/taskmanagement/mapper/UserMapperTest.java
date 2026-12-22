package com.manikandan.taskmanagement.mapper;

import com.manikandan.taskmanagement.dto.request.UserRequestDTO;
import com.manikandan.taskmanagement.dto.response.UserResponseDTO;

import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.enums.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {

        userMapper = new UserMapper();

    }

    @Test
    void shouldConvertRequestDTOToEntity() {

        UserRequestDTO request = new UserRequestDTO(
                "Manikandan",
                "mani@example.com",
                Role.TEAM_MEMBER
        );

        User user = userMapper.toEntity(request);

        assertNotNull(user);

        assertEquals("Manikandan", user.getName());

        assertEquals(
                "mani@example.com",
                user.getEmail()
        );

        assertEquals(
                Role.TEAM_MEMBER,
                user.getRole()
        );

        assertTrue(user.isActive());

        assertNull(user.getId());

        assertNull(user.getPassword());
    }

    @Test
    void shouldConvertEntityToResponseDTO() {

        User user = new User();

        user.setId(1L);
        user.setName("Manikandan");
        user.setEmail("mani@example.com");
        user.setRole(Role.ADMIN);
        user.setActive(true);
        user.setPassword("sensitive-value");

        UserResponseDTO response =
                userMapper.toResponseDTO(user);

        assertNotNull(response);

        assertEquals(1L, response.id());

        assertEquals(
                "Manikandan",
                response.name()
        );

        assertEquals(
                "mani@example.com",
                response.email()
        );

        assertEquals(
                Role.ADMIN,
                response.role()
        );

        assertTrue(response.active());

        // Response DTO does not define a password field.
        assertFalse(
                java.util.Arrays.stream(
                        UserResponseDTO.class.getRecordComponents()
                ).anyMatch(component ->
                        component.getName().equals("password")
                )
        );
    }

    @Test
    void shouldUpdateExistingUser() {

        User user = new User();

        user.setId(1L);
        user.setName("Old Name");
        user.setEmail("old@example.com");
        user.setRole(Role.TEAM_MEMBER);
        user.setActive(false);

        UserRequestDTO request = new UserRequestDTO(
                "Updated Name",
                "updated@example.com",
                Role.MANAGER
        );

        userMapper.updateEntity(user, request);

        assertEquals(1L, user.getId());

        assertEquals(
                "Updated Name",
                user.getName()
        );

        assertEquals(
                "updated@example.com",
                user.getEmail()
        );

        assertEquals(
                Role.MANAGER,
                user.getRole()
        );

        assertFalse(user.isActive());
    }
}