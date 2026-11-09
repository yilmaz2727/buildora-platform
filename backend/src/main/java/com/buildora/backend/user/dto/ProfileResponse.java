package com.buildora.backend.user.dto;
import java.util.List;
import java.util.stream.Collectors;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.entity.UserProfile;
import com.buildora.backend.user.profile.dto.ProfileEntryResponses.*;
public record ProfileResponse(Long userId,String name,String bio,List<String> skills,String githubUrl,String portfolioUrl,String professionalTitle,String city,String linkedinUrl,String projectInterests,String contributionRoles,String weeklyAvailability,List<EducationResponse> education,List<ExperienceResponse> experiences,List<ProjectResponse> projects,List<CertificationResponse> certifications, boolean hasPhoto) {
 public static ProfileResponse empty(User u, boolean hasPhoto){return new ProfileResponse(u.getId(),u.getName(),null,List.<String>of(),null,null,null,null,null,null,null,null,List.of(),List.of(),List.of(),List.of(),hasPhoto);}
 public static ProfileResponse from(UserProfile p, boolean hasPhoto){return new ProfileResponse(p.getUserId(),p.getUser().getName(),p.getBio(),p.getSkills(),p.getGithubUrl(),p.getPortfolioUrl(),p.getProfessionalTitle(),p.getCity(),p.getLinkedinUrl(),p.getProjectInterests(),p.getContributionRoles(),p.getWeeklyAvailability(),p.getEducation().stream().map(EducationResponse::from).collect(Collectors.toList()),p.getExperiences().stream().map(ExperienceResponse::from).collect(Collectors.toList()),p.getProjects().stream().map(ProjectResponse::from).collect(Collectors.toList()),p.getCertifications().stream().map(CertificationResponse::from).collect(Collectors.toList()),hasPhoto);}
}
