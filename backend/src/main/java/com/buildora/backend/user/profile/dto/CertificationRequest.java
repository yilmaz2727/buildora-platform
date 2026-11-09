package com.buildora.backend.user.profile.dto;
import java.time.LocalDate;
import jakarta.validation.constraints.*;
public record CertificationRequest(@NotBlank @Size(max=200) String name,@NotBlank @Size(max=200) String issuer,@NotNull LocalDate issuedDate,LocalDate expiresDate,@Size(max=160) String credentialId,@Size(max=2048) String verificationUrl) {}
