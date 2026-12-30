package com.manikandan.taskmanagement.controller;

import com.manikandan.taskmanagement.dto.request.TaskRequestDTO;
import com.manikandan.taskmanagement.dto.response.TaskResponseDTO;
import com.manikandan.taskmanagement.service.TaskService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.ResponseEntity;

import com.manikandan.taskmanagement.dto.request.TaskAssignmentRequestDTO;
import com.manikandan.taskmanagement.dto.request.TaskPriorityUpdateDTO;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import com.manikandan.taskmanagement.dto.request.DeadlineUpdateRequestDTO;
import com.manikandan.taskmanagement.dto.request.TaskPriorityUpdateDTO;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO request
    ) {

        TaskResponseDTO response = taskService.createTask(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    // GET ALL TASKS
    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> getAllTasks(
            @PageableDefault(
                    size = 10,
                    sort = "id"
            ) Pageable pageable
    ) {

        return ResponseEntity.ok(
                taskService.getAllTasks(pageable)
        );
    }

    // GET TASK BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                taskService.getTaskById(id)
        );
    }

    // ==========================================
// UPDATE TASK DEADLINE
// ==========================================

@PatchMapping("/{id}/deadline")
public ResponseEntity<TaskResponseDTO> updateDeadline(
        @PathVariable Long id,
        @Valid @RequestBody DeadlineUpdateRequestDTO request
) {

    TaskResponseDTO response =
            taskService.updateTaskDeadline(id, request);

    return ResponseEntity.ok(response);
}

// ==========================================
// UPDATE TASK PRIORITY
// ==========================================

@PatchMapping("/{id}/priority")
public ResponseEntity<TaskResponseDTO> updateTaskPriority(
        @PathVariable Long id,
        @Valid @RequestBody TaskPriorityUpdateDTO request
) {

    TaskResponseDTO response =
            taskService.updateTaskPriority(id, request);

    return ResponseEntity.ok(response);
}

    // UPDATE TASK
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO request
    ) {

        return ResponseEntity.ok(
                taskService.updateTask(id, request)
        );
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id
    ) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }

    // ==========================================
// ASSIGN / REASSIGN TASK
// ==========================================

@PatchMapping("/{id}/assign")
public ResponseEntity<TaskResponseDTO> assignTask(
        @PathVariable Long id,
        @Valid @RequestBody TaskAssignmentRequestDTO request
) {

    TaskResponseDTO response =
            taskService.assignTask(id, request);

    return ResponseEntity.ok(response);
}
}