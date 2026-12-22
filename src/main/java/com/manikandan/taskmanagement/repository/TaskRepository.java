package com.manikandan.taskmanagement.repository;

import com.manikandan.taskmanagement.entity.Task;

import com.manikandan.taskmanagement.enums.TaskPriority;
import com.manikandan.taskmanagement.enums.TaskStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Find tasks by status
    List<Task> findByStatus(TaskStatus status);

    // Find tasks by priority
    List<Task> findByPriority(TaskPriority priority);

    // Find tasks assigned to a specific user
    List<Task> findByAssignedToId(Long userId);

    // Find tasks belonging to a project
    List<Task> findByProjectId(Long projectId);

    // Find overdue tasks excluding a specified status
    List<Task> findByDueDateBeforeAndStatusNot(
            LocalDate dueDate,
            TaskStatus status
    );

    // Check whether a project contains tasks
    boolean existsByProjectId(Long projectId);

}