package com.buildora.backend.user.profile.entity;

import java.time.LocalDate;
import com.buildora.backend.user.entity.UserProfile;
import jakarta.persistence.*;

@Entity @Table(name = "profile_experience")
public class Experience {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id") private UserProfile profile;
    @Column(nullable=false,length=200) private String organization;
    @Column(name="role",nullable=false,length=160) private String role;
    @Column(name="experience_type",nullable=false,length=30) private String experienceType;
    @Column(length=2000) private String description;
    @Column(name="start_date",nullable=false) private LocalDate startDate;
    @Column(name="end_date") private LocalDate endDate;
    @Column(nullable=false) private boolean ongoing;
    protected Experience() {}
    public Experience(UserProfile p,String o,String r,String t,String d,LocalDate s,LocalDate e,boolean n){profile=p;organization=o;role=r;experienceType=t;description=d;startDate=s;endDate=e;ongoing=n;}
    public void update(String o,String r,String t,String d,LocalDate s,LocalDate e,boolean n){organization=o;role=r;experienceType=t;description=d;startDate=s;endDate=e;ongoing=n;}
    public Long getId(){return id;} public String getOrganization(){return organization;} public String getRole(){return role;} public String getExperienceType(){return experienceType;} public String getDescription(){return description;} public LocalDate getStartDate(){return startDate;} public LocalDate getEndDate(){return endDate;} public boolean isOngoing(){return ongoing;} public UserProfile getProfile(){return profile;}
}
