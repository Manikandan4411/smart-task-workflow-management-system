package com.manikandan.taskmanagement.service;

import com.manikandan.taskmanagement.dto.request.ProjectRequestDTO;
import com.manikandan.taskmanagement.dto.response.ProjectResponseDTO;
import com.manikandan.taskmanagement.entity.Project;
import com.manikandan.taskmanagement.entity.User;
import com.manikandan.taskmanagement.enums.Role;
import com.manikandan.taskmanagement.exception.ResourceConflictException;
import com.manikandan.taskmanagement.exception.ResourceNotFoundException;
import com.manikandan.taskmanagement.mapper.ProjectMapper;
import com.manikandan.taskmanagement.repository.ProjectRepository;
import com.manikandan.taskmanagement.repository.TaskRepository;
import com.manikandan.taskmanagement.repository.UserRepository;
import com.manikandan.taskmanagement.security.CurrentUserService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final ProjectMapper projectMapper;
    private final CurrentUserService currentUserService;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            TaskRepository taskRepository,
            ProjectMapper projectMapper,
            CurrentUserService currentUserService
    ) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.projectMapper = projectMapper;
        this.currentUserService = currentUserService;
    }

    // ==========================================
    // CREATE PROJECT
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public ProjectResponseDTO createProject(
            ProjectRequestDTO request
    ) {

        User currentUser = currentUserService.getCurrentUser();

        // Prevent creator impersonation.
        if (request.createdById() != null
                && !request.createdById().equals(currentUser.getId())) {

            throw new AccessDeniedException(
                    "Project creator must be the authenticated user"
            );
        }

        Project project = projectMapper.toEntity(
                request,
                currentUser
        );

        // Enforce authenticated creator.
        project.setCreatedBy(currentUser);

        Project savedProject =
                projectRepository.saveAndFlush(project);

        return projectMapper.toResponseDTO(savedProject);
    }

    // ==========================================
    // GET ALL PROJECTS
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional(readOnly = true)
    public Page<ProjectResponseDTO> getAllProjects(
            Pageable pageable
    ) {

        User currentUser = currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {

            return projectRepository.findAll(pageable)
                    .map(projectMapper::toResponseDTO);
        }

        return projectRepository
                .findByCreatedById(currentUser.getId(), pageable)
                .map(projectMapper::toResponseDTO);
    }

    // ==========================================
    // GET PROJECT BY ID
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {

        Project project = findProjectById(id);

        validateProjectAccess(project);

        return projectMapper.toResponseDTO(project);
    }

    // ==========================================
    // UPDATE PROJECT
    // ==========================================

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public ProjectResponseDTO updateProject(
            Long id,
            ProjectRequestDTO request
    ) {

        Project existingProject = findProjectById(id);

        validateProjectAccess(existingProject);

        Long originalCreatorId =
                existingProject.getCreatedBy().getId();

        if (request.createdById() != null
                && !originalCreatorId.equals(request.createdById())) {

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

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional
    public void deleteProject(Long id) {

        Project project = findProjectById(id);

        validateProjectAccess(project);

        boolean hasTasks =
                taskRepository.existsByProjectId(id);

        if (hasTasks) {

            throw new ResourceConflictException(
                    "Cannot delete project because it contains tasks"
            );
        }

        projectRepository.delete(project);
        projectRepository.flush();
    }

    // ==========================================
    // PROJECT ACCESS VALIDATION
    // ==========================================

    private void validateProjectAccess(Project project) {

        User currentUser = currentUserService.getCurrentUser();

        if (currentUser.getRole() == Role.ADMIN) {
            return;
        }

        if (currentUser.getRole() == Role.MANAGER
                && project.getCreatedBy() != null
                && project.getCreatedBy().getId()
                        .equals(currentUser.getId())) {

            return;
        }

        throw new AccessDeniedException(
                "You are not authorized to access this project"
        );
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
}