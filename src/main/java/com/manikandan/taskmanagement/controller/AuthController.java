package com.manikandan.taskmanagement.controller;

import com.manikandan.taskmanagement.dto.request.AuthRequestDTO;
import com.manikandan.taskmanagement.dto.request.RegisterRequestDTO;

import com.manikandan.taskmanagement.dto.response.AuthResponseDTO;

import com.manikandan.taskmanagement.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ==========================================
    // REGISTER
    // ==========================================

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(
            @Valid @RequestBody RegisterRequestDTO request
    ) {

        AuthResponseDTO response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // LOGIN
    // ==========================================

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody AuthRequestDTO request
    ) {

        AuthResponseDTO response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}