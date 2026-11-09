package com.buildora.backend.user.entity;

import java.util.ArrayList;
import java.util.List;

import com.buildora.backend.user.profile.entity.Certification;
import com.buildora.backend.user.profile.entity.Education;
import com.buildora.backend.user.profile.entity.Experience;
import com.buildora.backend.user.profile.entity.ProfileProject;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(length = 1000)
    private String bio;

    @Column(name = "github_url", length = 2048)
    private String githubUrl;

    @Column(name = "portfolio_url", length = 2048)
    private String portfolioUrl;

    @Column(name = "professional_title", length = 160)
    private String professionalTitle;

    @Column(length = 120)
    private String city;

    @Column(name = "linkedin_url", length = 2048)
    private String linkedinUrl;

    @Column(name = "project_interests", length = 1000)
    private String projectInterests;

    @Column(name = "contribution_roles", length = 1000)
    private String contributionRoles;

    @Column(name = "weekly_availability", length = 120)
    private String weeklyAvailability;

    @ElementCollection
    @CollectionTable(name = "user_profile_skills", joinColumns = @JoinColumn(name = "user_id"))
    @OrderColumn(name = "skill_order")
    @Column(name = "skill", nullable = false, length = 50)
    private List<String> skills = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Education> education = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Experience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProfileProject> projects = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Certification> certifications = new ArrayList<>();

    protected UserProfile() {
    }

    public UserProfile(User user) {
        this.user = user;
    }

    public void update(String bio, List<String> skills, String githubUrl, String portfolioUrl,
            String professionalTitle, String city, String linkedinUrl, String projectInterests,
            String contributionRoles, String weeklyAvailability) {
        this.bio = bio;
        this.skills.clear();
        this.skills.addAll(skills);
        this.githubUrl = githubUrl;
        this.portfolioUrl = portfolioUrl;
        this.professionalTitle = professionalTitle;
        this.city = city;
        this.linkedinUrl = linkedinUrl;
        this.projectInterests = projectInterests;
        this.contributionRoles = contributionRoles;
        this.weeklyAvailability = weeklyAvailability;
    }

    public Long getUserId() {
        return userId;
    }

    public User getUser() {
        return user;
    }

    public String getBio() {
        return bio;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public List<String> getSkills() {
        return List.copyOf(skills);
    }

    public List<Education> getEducation() { return List.copyOf(education); }
    public List<Experience> getExperiences() { return List.copyOf(experiences); }
    public List<ProfileProject> getProjects() { return List.copyOf(projects); }
    public List<Certification> getCertifications() { return List.copyOf(certifications); }
    public String getProfessionalTitle() { return professionalTitle; }
    public String getCity() { return city; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getProjectInterests() { return projectInterests; }
    public String getContributionRoles() { return contributionRoles; }
    public String getWeeklyAvailability() { return weeklyAvailability; }

    public void addEducation(Education value) { education.add(value); }
    public void addExperience(Experience value) { experiences.add(value); }
    public void addProject(ProfileProject value) { projects.add(value); }
    public void addCertification(Certification value) { certifications.add(value); }
    public void removeEducation(Education value) { education.remove(value); }
    public void removeExperience(Experience value) { experiences.remove(value); }
    public void removeProject(ProfileProject value) { projects.remove(value); }
    public void removeCertification(Certification value) { certifications.remove(value); }
}
