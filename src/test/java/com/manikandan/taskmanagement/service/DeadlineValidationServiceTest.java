package com.manikandan.taskmanagement.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class DeadlineValidationServiceTest {

    private DeadlineValidationService deadlineValidationService;

    @BeforeEach
    void setUp() {

        Clock fixedClock = Clock.fixed(
                Instant.parse("2026-12-24T06:30:00Z"),
                ZoneId.of("Asia/Kolkata")
        );

        deadlineValidationService =
                new DeadlineValidationService(fixedClock);
    }

    @Test
    void shouldAcceptFutureDeadline() {

        LocalDate dueDate =
                LocalDate.of(2026, 12, 30);

        assertDoesNotThrow(() ->
                deadlineValidationService
                        .validateNewDeadline(dueDate)
        );
    }

    @Test
    void shouldRejectPastDeadline() {

        LocalDate dueDate =
                LocalDate.of(2026, 12, 20);

        assertThrows(
                IllegalArgumentException.class,
                () -> deadlineValidationService
                        .validateNewDeadline(dueDate)
        );
    }

    @Test
    void shouldRejectDeadlineEqualToCreationDate() {

        LocalDate creationDate =
                LocalDate.of(2026, 12, 24);

        LocalDate dueDate =
                LocalDate.of(2026, 12, 24);

        assertThrows(
                IllegalArgumentException.class,
                () -> deadlineValidationService
                        .validateDeadlineUpdate(
                                dueDate,
                                creationDate
                        )
        );
    }

    @Test
    void shouldAcceptDeadlineAfterCreationDate() {

        LocalDate creationDate =
                LocalDate.of(2026, 12, 24);

        LocalDate dueDate =
                LocalDate.of(2026, 12, 30);

        assertDoesNotThrow(() ->
                deadlineValidationService
                        .validateDeadlineUpdate(
                                dueDate,
                                creationDate
                        )
        );
    }

    @Test
    void shouldDetectOverdueTask() {

        LocalDate dueDate =
                LocalDate.of(2026, 12, 20);

        assertTrue(
                deadlineValidationService
                        .isOverdue(dueDate, false)
        );
    }

    @Test
    void shouldExcludeCompletedTaskFromOverdue() {

        LocalDate dueDate =
                LocalDate.of(2026, 12, 20);

        assertFalse(
                deadlineValidationService
                        .isOverdue(dueDate, true)
        );
    }

    @Test
    void shouldNotMarkFutureTaskOverdue() {

        LocalDate dueDate =
                LocalDate.of(2026, 12, 30);

        assertFalse(
                deadlineValidationService
                        .isOverdue(dueDate, false)
        );
    }
}