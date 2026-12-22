package com.manikandan.taskmanagement.dto.response;

import java.time.LocalDateTime;

public record ProjectResponseDTO(

        Long id,

        String name,

        String description,

        Long createdById,

        String createdByName,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}