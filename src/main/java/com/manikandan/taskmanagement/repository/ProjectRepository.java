package com.manikandan.taskmanagement.repository;

import com.manikandan.taskmanagement.entity.Project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Find projects by name
    List<Project> findByName(String name);

    // Find projects created by a specific user
    List<Project> findByCreatedById(Long userId);

}