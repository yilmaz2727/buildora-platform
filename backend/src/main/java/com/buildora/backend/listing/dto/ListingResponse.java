package com.buildora.backend.listing.dto;

import java.time.Instant;
import java.util.List;

import com.buildora.backend.listing.entity.Listing;
import com.buildora.backend.project.entity.WorkMode;

public record ListingResponse(
        Long id,
        String title,
        String description,
        Long createdBy,
        String createdByName,
        Long projectId,
        String projectName,
        String roleName,
        String responsibilities,
        String expectations,
        List<String> technologies,
        WorkMode workMode,
        String city,
        Integer weeklyHours,
        Instant applicationDeadline,
        boolean expired,
        Instant createdAt,
        Instant updatedAt) {

    public static ListingResponse from(Listing listing) {
        return new ListingResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getCreatedBy().getId(),
                listing.getCreatedBy().getName(),
                listing.getProject() == null ? null : listing.getProject().getId(),
                listing.getProject() == null ? null : listing.getProject().getName(),
                listing.getRoleName(),
                listing.getResponsibilities(),
                listing.getExpectations(),
                List.copyOf(listing.getTechnologies()),
                listing.getWorkMode(),
                listing.getCity(),
                listing.getWeeklyHours(),
                listing.getApplicationDeadline(),
                listing.isExpired(Instant.now()),
                listing.getCreatedAt(),
                listing.getUpdatedAt());
    }
}
