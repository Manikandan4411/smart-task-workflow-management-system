package com.manikandan.taskmanagement.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder =
                new PasswordEncoderConfig().passwordEncoder();
    }

    @Test
    void shouldEncodePassword() {

        String rawPassword = "Test@12345";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(encodedPassword.startsWith("$2"));
    }

    @Test
    void shouldMatchCorrectPassword() {

        String rawPassword = "Test@12345";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertTrue(
                passwordEncoder.matches(
                        rawPassword,
                        encodedPassword
                )
        );
    }

    @Test
    void shouldRejectIncorrectPassword() {

        String encodedPassword =
                passwordEncoder.encode("Test@12345");

        assertFalse(
                passwordEncoder.matches(
                        "WrongPassword",
                        encodedPassword
                )
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String password = "Test@12345";

        String firstHash =
                passwordEncoder.encode(password);

        String secondHash =
                passwordEncoder.encode(password);

        assertNotEquals(firstHash, secondHash);

        assertTrue(
                passwordEncoder.matches(password, firstHash)
        );

        assertTrue(
                passwordEncoder.matches(password, secondHash)
        );
    }
}