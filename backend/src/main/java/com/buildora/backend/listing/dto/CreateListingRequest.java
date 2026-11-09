package com.buildora.backend.listing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.time.Instant;
import java.util.List;
import com.buildora.backend.project.entity.WorkMode;

public record CreateListingRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 5000) String description,
        Long projectId,
        @Size(max = 160) String roleName,
        @Size(max = 3000) String responsibilities,
        @Size(max = 3000) String expectations,
        @Size(max = 15) List<String> technologies,
        WorkMode workMode,
        @Size(max = 120) String city,
        @Min(1) @Max(80) Integer weeklyHours,
        Instant applicationDeadline) {
}
