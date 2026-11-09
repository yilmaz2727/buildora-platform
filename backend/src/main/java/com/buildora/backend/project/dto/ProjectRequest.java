package com.buildora.backend.project.dto;

import java.time.LocalDate;
import java.util.List;

import com.buildora.backend.project.entity.MaturityStage;
import com.buildora.backend.project.entity.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 1000) String purpose,
        @NotBlank @Size(max = 5000) String description,
        @NotNull MaturityStage maturityStage,
        @NotNull WorkMode workMode,
        @Size(max = 120) String city,
        LocalDate startDate,
        LocalDate estimatedEndDate,
        @Size(max = 30) List<String> technologies,
        @Size(max = 30) List<String> collaborationTools) {
}
