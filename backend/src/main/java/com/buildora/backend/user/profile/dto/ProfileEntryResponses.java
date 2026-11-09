package com.buildora.backend.user.profile.dto;
import java.time.LocalDate;
import com.buildora.backend.user.profile.entity.*;
public final class ProfileEntryResponses {
 private ProfileEntryResponses() {}
 public record EducationResponse(Long id,String institution,String program,LocalDate startDate,LocalDate endDate,boolean ongoing){public static EducationResponse from(Education e){return new EducationResponse(e.getId(),e.getInstitution(),e.getProgram(),e.getStartDate(),e.getEndDate(),e.isOngoing());}}
 public record ExperienceResponse(Long id,String organization,String role,String experienceType,String description,LocalDate startDate,LocalDate endDate,boolean ongoing){public static ExperienceResponse from(Experience e){return new ExperienceResponse(e.getId(),e.getOrganization(),e.getRole(),e.getExperienceType(),e.getDescription(),e.getStartDate(),e.getEndDate(),e.isOngoing());}}
 public record ProjectResponse(Long id,String name,String description,String role,String technologies,String githubUrl,String demoUrl){public static ProjectResponse from(ProfileProject p){return new ProjectResponse(p.getId(),p.getName(),p.getDescription(),p.getRole(),p.getTechnologies(),p.getGithubUrl(),p.getDemoUrl());}}
 public record CertificationResponse(Long id,String name,String issuer,LocalDate issuedDate,LocalDate expiresDate,String credentialId,String verificationUrl){public static CertificationResponse from(Certification c){return new CertificationResponse(c.getId(),c.getName(),c.getIssuer(),c.getIssuedDate(),c.getExpiresDate(),c.getCredentialId(),c.getVerificationUrl());}}
}
