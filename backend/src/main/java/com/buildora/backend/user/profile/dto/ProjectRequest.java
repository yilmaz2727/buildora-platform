package com.buildora.backend.user.profile.dto;
import jakarta.validation.constraints.*;
public record ProjectRequest(@NotBlank @Size(max=200) String name,@NotBlank @Size(max=2000) String description,@NotBlank @Size(max=160) String role,@Size(max=500) String technologies,@Size(max=2048) String githubUrl,@Size(max=2048) String demoUrl) {}
