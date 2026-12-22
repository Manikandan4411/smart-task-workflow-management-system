package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.ProjectRequestDTO;
import com.manikandan.taskmanagement.dto.response.ProjectResponseDTO;

import com.manikandan.taskmanagement.entity.Project;
import com.manikandan.taskmanagement.entity.User;

import com.manikandan.taskmanagement.exception.ResourceConflictException;
import com.manikandan.taskmanagement.exception.ResourceNotFoundException;

import com.manikandan.taskmanagement.mapper.ProjectMapper;

import com.manikandan.taskmanagement.repository.ProjectRepository;
import com.manikandan.taskmanagement.repository.TaskRepository;
import com.manikandan.taskmanagement.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskRepository taskRepository,
            ProjectMapper projectMapper
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.projectMapper = projectMapper;
    }

    // ==========================================
    // CREATE PROJECT
    // ==========================================

    @Transactional
    public ProjectResponseDTO createProject(
            ProjectRequestDTO request
    ) {

        User creator = findUserById(request.createdById());

        Project project = projectMapper.toEntity(
                request,
                creator
        );

        Project savedProject =
                projectRepository.saveAndFlush(project);

        return projectMapper.toResponseDTO(savedProject);
    }

    // ==========================================
    // GET ALL PROJECTS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProjectResponseDTO> getAllProjects(
            Pageable pageable
    ) {

        return projectRepository.findAll(pageable)
                .map(projectMapper::toResponseDTO);
    }

    // ==========================================
    // GET PROJECT BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {

        Project project = findProjectById(id);

        return projectMapper.toResponseDTO(project);
    }

    // ==========================================
    // UPDATE PROJECT
    // ==========================================

    @Transactional
    public ProjectResponseDTO updateProject(
            Long id,
            ProjectRequestDTO request
    ) {

        Project existingProject = findProjectById(id);

        Long originalCreatorId =
                existingProject.getCreatedBy().getId();

        if (!originalCreatorId.equals(request.createdById())) {

            throw new ResourceConflictException(
                    "Project creator cannot be changed"
            );
        }

        projectMapper.updateEntity(
                existingProject,
                request
        );

        Project updatedProject =
                projectRepository.saveAndFlush(existingProject);

        return projectMapper.toResponseDTO(updatedProject);
    }

    // ==========================================
    // DELETE PROJECT
    // ==========================================

    @Transactional
    public void deleteProject(Long id) {

        Project project = findProjectById(id);

        boolean hasTasks = taskRepository.existsByProjectId(id);

        if (hasTasks) {

            throw new ResourceConflictException(
                    "Cannot delete project because it contains tasks"
            );
        }

        projectRepository.delete(project);

        projectRepository.flush();
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private Project findProjectById(Long id) {

        return projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found with ID: " + id
                        )
                );
    }

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }
}