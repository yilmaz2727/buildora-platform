package com.buildora.backend.project.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.buildora.backend.project.entity.Project;
import com.buildora.backend.project.entity.ProjectStatus;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Page<Project> findByOwnerIdAndWorkStatus(Long ownerId, ProjectStatus status, Pageable pageable);
    Optional<Project> findByIdAndOwnerIdAndWorkStatus(Long id, Long ownerId, ProjectStatus status);
}
