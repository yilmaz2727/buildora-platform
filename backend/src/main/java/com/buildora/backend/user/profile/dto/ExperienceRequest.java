package com.buildora.backend.user.profile.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
public record ExperienceRequest(@NotBlank @Size(max=200) String organization,@NotBlank @Size(max=160) String role,@NotBlank @Size(max=30) String experienceType,@Size(max=2000) String description,@NotNull LocalDate startDate,LocalDate endDate,boolean ongoing) {}
