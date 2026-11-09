package com.buildora.backend.listing.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.buildora.backend.user.entity.User;
import com.buildora.backend.project.entity.Project;
import com.buildora.backend.project.entity.WorkMode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name = "listings")
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(name = "role_name", length = 160)
    private String roleName;

    @Column(length = 3000)
    private String responsibilities;

    @Column(length = 3000)
    private String expectations;

    @ElementCollection
    @CollectionTable(name = "listing_technologies", joinColumns = @JoinColumn(name = "listing_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "name", nullable = false, length = 50)
    private List<String> technologies = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", length = 20)
    private WorkMode workMode;

    @Column(length = 120)
    private String city;

    @Column(name = "weekly_hours")
    private Integer weeklyHours;

    @Column(name = "application_deadline")
    private Instant applicationDeadline;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Listing() {
    }

    public Listing(String title, String description, User createdBy) {
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
    }

    public void update(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void updateDetails(Project project, String roleName, String responsibilities, String expectations,
            List<String> technologies, WorkMode workMode, String city, Integer weeklyHours, Instant applicationDeadline) {
        this.project = project;
        this.roleName = roleName;
        this.responsibilities = responsibilities;
        this.expectations = expectations;
        this.technologies.clear();
        this.technologies.addAll(technologies);
        this.workMode = workMode;
        this.city = city;
        this.weeklyHours = weeklyHours;
        this.applicationDeadline = applicationDeadline;
    }

    public boolean isExpired(Instant now) {
        return applicationDeadline != null && !applicationDeadline.isAfter(now);
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public Project getProject() { return project; }
    public String getRoleName() { return roleName; }
    public String getResponsibilities() { return responsibilities; }
    public String getExpectations() { return expectations; }
    public List<String> getTechnologies() { return technologies; }
    public WorkMode getWorkMode() { return workMode; }
    public String getCity() { return city; }
    public Integer getWeeklyHours() { return weeklyHours; }
    public Instant getApplicationDeadline() { return applicationDeadline; }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
