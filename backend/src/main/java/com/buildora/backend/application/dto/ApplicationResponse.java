package com.buildora.backend.application.dto;

import java.time.Instant;

import com.buildora.backend.application.entity.Application;
import com.buildora.backend.application.entity.ApplicationStatus;

public record ApplicationResponse(
        Long id,
        Long listingId,
        Long applicantId,
        String message,
        ApplicationStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static ApplicationResponse from(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getListing().getId(),
                application.getApplicant().getId(),
                application.getMessage(),
                application.getStatus(),
                application.getCreatedAt(),
                application.getUpdatedAt());
    }
}
