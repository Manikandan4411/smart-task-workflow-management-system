package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.UserRequestDTO;
import com.manikandan.taskmanagement.dto.response.UserResponseDTO;
import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.exception.DuplicateResourceException;
import com.manikandan.taskmanagement.exception.ResourceNotFoundException;
import com.manikandan.taskmanagement.mapper.UserMapper;
import com.manikandan.taskmanagement.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // ==========================================
    // CREATE USER
    // ==========================================

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already exists: " + email
            );
        }

        User user = userMapper.toEntity(request);

        user.setEmail(email);

        // Encrypt password before storing it
        String rawPassword = request.password();

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        user.setPassword(
                passwordEncoder.encode(rawPassword)
        );

        User savedUser = userRepository.saveAndFlush(user);

        return userMapper.toResponseDTO(savedUser);
    }

    // ==========================================
    // GET ALL USERS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {

        return userRepository.findAll(pageable)
                .map(userMapper::toResponseDTO);
    }

    // ==========================================
    // GET USER BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {

        User user = findUserById(id);

        return userMapper.toResponseDTO(user);
    }

    // ==========================================
    // UPDATE USER
    // ==========================================

    @Transactional
    public UserResponseDTO updateUser(
            Long id,
            UserRequestDTO request
    ) {

        User existingUser = findUserById(id);

        String email = normalizeEmail(request.email());

        if (!existingUser.getEmail().equals(email)
                && userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already exists: " + email
            );
        }

        // Preserve sensitive fields during ordinary updates
        String existingPassword = existingUser.getPassword();
        var existingRole = existingUser.getRole();
        Boolean existingActiveStatus = existingUser.isActive();

        userMapper.updateEntity(existingUser, request);

        existingUser.setEmail(email);

        // Ordinary user updates must not modify these fields
        existingUser.setPassword(existingPassword);
        existingUser.setRole(existingRole);
        existingUser.setActive(existingActiveStatus);

        User updatedUser =
                userRepository.saveAndFlush(existingUser);

        return userMapper.toResponseDTO(updatedUser);
    }

    // ==========================================
    // ACTIVATE / DEACTIVATE USER
    // ==========================================

    @Transactional
    public UserResponseDTO updateUserStatus(
            Long id,
            Boolean active
    ) {

        if (active == null) {
            throw new IllegalArgumentException(
                    "Active status is required"
            );
        }

        User user = findUserById(id);

        user.setActive(active);

        User updatedUser = userRepository.saveAndFlush(user);

        return userMapper.toResponseDTO(updatedUser);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}