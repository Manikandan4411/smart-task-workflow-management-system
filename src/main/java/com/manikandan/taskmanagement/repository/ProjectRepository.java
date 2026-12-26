package com.manikandan.taskmanagement.repository;

import com.manikandan.taskmanagement.entity.Project;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ==========================================
    // FIND PROJECTS BY NAME
    // ==========================================

    List<Project> findByName(String name);

    // ==========================================
    // FIND PROJECTS CREATED BY USER
    // ==========================================

    List<Project> findByCreatedById(Long userId);

    // ==========================================
    // FIND PROJECTS CREATED BY USER - PAGINATED
    // ==========================================

    Page<Project> findByCreatedById(
            Long createdById,
            Pageable pageable
    );
}