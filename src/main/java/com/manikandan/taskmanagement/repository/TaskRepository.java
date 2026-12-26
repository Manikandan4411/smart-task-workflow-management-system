package com.manikandan.taskmanagement.repository;

import com.manikandan.taskmanagement.entity.Task;

import com.manikandan.taskmanagement.enums.TaskPriority;
import com.manikandan.taskmanagement.enums.TaskStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // ==========================================
    // FIND TASKS BY STATUS
    // ==========================================

    List<Task> findByStatus(TaskStatus status);

    // ==========================================
    // FIND TASKS BY PRIORITY
    // ==========================================

    List<Task> findByPriority(TaskPriority priority);

    // ==========================================
    // FIND TASKS ASSIGNED TO A USER
    // ==========================================

    List<Task> findByAssignedToId(Long userId);

    // ==========================================
    // FIND TASKS ASSIGNED TO USER - PAGINATED
    // ==========================================

    Page<Task> findByAssignedToId(
            Long assignedToId,
            Pageable pageable
    );

    // ==========================================
    // FIND TASKS BELONGING TO PROJECT
    // ==========================================

    List<Task> findByProjectId(Long projectId);

    // ==========================================
    // FIND TASKS IN PROJECTS CREATED BY USER
    // ==========================================

    Page<Task> findByProjectCreatedById(
            Long createdById,
            Pageable pageable
    );

    // ==========================================
    // FIND OVERDUE TASKS
    // ==========================================

    List<Task> findByDueDateBeforeAndStatusNot(
            LocalDate dueDate,
            TaskStatus status
    );

    // ==========================================
    // CHECK WHETHER PROJECT CONTAINS TASKS
    // ==========================================

    boolean existsByProjectId(Long projectId);
}