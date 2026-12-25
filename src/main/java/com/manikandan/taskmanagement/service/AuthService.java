package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.AuthRequestDTO;
import com.manikandan.taskmanagement.dto.request.RegisterRequestDTO;
import com.manikandan.taskmanagement.dto.response.AuthResponseDTO;

import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.enums.Role;

import com.manikandan.taskmanagement.exception.DuplicateResourceException;

import com.manikandan.taskmanagement.repository.UserRepository;

import com.manikandan.taskmanagement.security.JwtService;
import com.manikandan.taskmanagement.security.CustomUserDetailsService;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // ==========================================
    // REGISTER
    // ==========================================

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Email already registered"
            );
        }

        User user = new User();

        user.setName(request.name().trim());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setRole(Role.TEAM_MEMBER);
        user.setActive(true);

        User savedUser = userRepository.saveAndFlush(user);

        return toResponse(savedUser, null);
    }

    // ==========================================
    // LOGIN
    // ==========================================

    @Transactional(readOnly = true)
    public AuthResponseDTO login(AuthRequestDTO request) {

        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!user.isActive()) {
            throw new IllegalStateException(
                    "User account is inactive"
            );
        }

        if (user.getPassword() == null ||
                !passwordEncoder.matches(
                        request.password(),
                        user.getPassword()
                )) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(email);

        String token = jwtService.generateToken(userDetails);

        return toResponse(user, token);
    }

    // ==========================================
    // RESPONSE MAPPER
    // ==========================================

    private AuthResponseDTO toResponse(
            User user,
            String token
    ) {

        return new AuthResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                token,
                token == null ? null : "Bearer"
        );
    }

    // ==========================================
    // NORMALIZE EMAIL
    // ==========================================

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}