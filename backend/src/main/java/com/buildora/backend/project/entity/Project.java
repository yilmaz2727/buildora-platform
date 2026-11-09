package com.buildora.backend.project.entity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.buildora.backend.user.entity.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 1000)
    private String purpose;

    @Column(nullable = false, length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "maturity_stage", nullable = false, length = 20)
    private MaturityStage maturityStage;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false, length = 20)
    private WorkMode workMode;

    @Column(length = 120)
    private String city;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "estimated_end_date")
    private LocalDate estimatedEndDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_status", nullable = false, length = 20)
    private ProjectStatus workStatus = ProjectStatus.DRAFT;

    @ElementCollection
    @CollectionTable(name = "project_technologies", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "name", nullable = false, length = 80)
    private List<String> technologies = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "project_collaboration_tools", joinColumns = @JoinColumn(name = "project_id"))
    @OrderColumn(name = "item_order")
    @Column(name = "name", nullable = false, length = 80)
    private List<String> collaborationTools = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Project() {}

    public Project(User owner) {
        this.owner = owner;
    }

    public void update(String name, String purpose, String description, MaturityStage maturityStage,
            WorkMode workMode, String city, LocalDate startDate, LocalDate estimatedEndDate,
            List<String> technologies, List<String> collaborationTools) {
        this.name = name;
        this.purpose = purpose;
        this.description = description;
        this.maturityStage = maturityStage;
        this.workMode = workMode;
        this.city = city;
        this.startDate = startDate;
        this.estimatedEndDate = estimatedEndDate;
        this.technologies.clear();
        this.technologies.addAll(technologies);
        this.collaborationTools.clear();
        this.collaborationTools.addAll(collaborationTools);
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

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getName() { return name; }
    public String getPurpose() { return purpose; }
    public String getDescription() { return description; }
    public MaturityStage getMaturityStage() { return maturityStage; }
    public WorkMode getWorkMode() { return workMode; }
    public String getCity() { return city; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEstimatedEndDate() { return estimatedEndDate; }
    public ProjectStatus getWorkStatus() { return workStatus; }
    public List<String> getTechnologies() { return technologies; }
    public List<String> getCollaborationTools() { return collaborationTools; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
