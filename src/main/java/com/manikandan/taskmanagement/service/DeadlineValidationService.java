package com.manikandan.taskmanagement.service;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class DeadlineValidationService {

    private final Clock clock;

    public DeadlineValidationService(Clock clock) {
        this.clock = clock;
    }

    // ==========================================
    // CURRENT DATE
    // ==========================================

    public LocalDate getCurrentDate() {
        return LocalDate.now(clock);
    }

    // ==========================================
    // VALIDATE NEW TASK DEADLINE
    // ==========================================

    public void validateNewDeadline(LocalDate dueDate) {

        if (dueDate == null) {
            throw new IllegalArgumentException(
                    "Task due date is required"
            );
        }

        LocalDate today = getCurrentDate();

        if (dueDate.isBefore(today)) {
            throw new IllegalArgumentException(
                    "Task due date cannot be in the past"
            );
        }
    }

    // ==========================================
    // VALIDATE DEADLINE UPDATE
    // ==========================================

    public void validateDeadlineUpdate(
            LocalDate dueDate,
            LocalDate creationDate
    ) {

        validateNewDeadline(dueDate);

        if (creationDate == null) {
            throw new IllegalArgumentException(
                    "Task creation date is required"
            );
        }

        if (!dueDate.isAfter(creationDate)) {
            throw new IllegalArgumentException(
                    "Task due date must be later than creation date"
            );
        }
    }

    // ==========================================
    // CHECK OVERDUE CONDITION
    // ==========================================

    public boolean isOverdue(
            LocalDate dueDate,
            boolean completed
    ) {

        if (dueDate == null || completed) {
            return false;
        }

        return dueDate.isBefore(getCurrentDate());
    }
}