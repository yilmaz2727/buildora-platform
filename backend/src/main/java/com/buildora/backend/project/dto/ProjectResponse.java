package com.buildora.backend.project.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.buildora.backend.project.entity.MaturityStage;
import com.buildora.backend.project.entity.Project;
import com.buildora.backend.project.entity.ProjectStatus;
import com.buildora.backend.project.entity.WorkMode;

public record ProjectResponse(
        Long id,
        String name,
        String purpose,
        String description,
        MaturityStage maturityStage,
        WorkMode workMode,
        String city,
        LocalDate startDate,
        LocalDate estimatedEndDate,
        List<String> technologies,
        List<String> collaborationTools,
        Long ownerId,
        ProjectStatus workStatus,
        Instant createdAt,
        Instant updatedAt) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(project.getId(), project.getName(), project.getPurpose(),
                project.getDescription(), project.getMaturityStage(), project.getWorkMode(),
                project.getCity(), project.getStartDate(), project.getEstimatedEndDate(),
                List.copyOf(project.getTechnologies()), List.copyOf(project.getCollaborationTools()),
                project.getOwner().getId(), project.getWorkStatus(), project.getCreatedAt(),
                project.getUpdatedAt());
    }
}
