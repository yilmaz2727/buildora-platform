package com.buildora.backend.user.profile.entity;

import java.time.LocalDate;

import com.buildora.backend.user.entity.UserProfile;

import jakarta.persistence.*;

@Entity
@Table(name = "profile_education")
public class Education {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private UserProfile profile;
    @Column(nullable = false, length = 200) private String institution;
    @Column(nullable = false, length = 200) private String program;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date") private LocalDate endDate;
    @Column(nullable = false) private boolean ongoing;
    protected Education() {}
    public Education(UserProfile p, String i, String pr, LocalDate s, LocalDate e, boolean o) { profile=p; institution=i; program=pr; startDate=s; endDate=e; ongoing=o; }
    public void update(String i, String pr, LocalDate s, LocalDate e, boolean o) { institution=i; program=pr; startDate=s; endDate=e; ongoing=o; }
    public Long getId(){return id;} public String getInstitution(){return institution;} public String getProgram(){return program;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public boolean isOngoing(){return ongoing;} public UserProfile getProfile(){return profile;}
}
