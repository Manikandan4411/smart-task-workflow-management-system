package com.manikandan.taskmanagement.mapper;

import com.manikandan.taskmanagement.dto.request.ProjectRequestDTO;
import com.manikandan.taskmanagement.dto.response.ProjectResponseDTO;

import com.manikandan.taskmanagement.entity.Project;
import com.manikandan.taskmanagement.entity.User;

import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    // Convert Request DTO to Entity
    public Project toEntity(
            ProjectRequestDTO request,
            User createdBy
    ) {

        Project project = new Project();

        project.setName(request.name());
        project.setDescription(request.description());
        project.setCreatedBy(createdBy);

        return project;
    }

    // Convert Entity to Response DTO
    public ProjectResponseDTO toResponseDTO(Project project) {

        User creator = project.getCreatedBy();

        return new ProjectResponseDTO(
                project.getId(),
                project.getName(),
                project.getDescription(),
                creator.getId(),
                creator.getName(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    // Update Existing Entity
    public void updateEntity(
            Project project,
            ProjectRequestDTO request
    ) {

        project.setName(request.name());
        project.setDescription(request.description());

    }
}