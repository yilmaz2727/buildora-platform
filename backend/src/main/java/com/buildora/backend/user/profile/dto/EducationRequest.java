package com.buildora.backend.user.profile.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
public record EducationRequest(@NotBlank @Size(max=200) String institution,@NotBlank @Size(max=200) String program,@NotNull LocalDate startDate,LocalDate endDate,boolean ongoing) {}
