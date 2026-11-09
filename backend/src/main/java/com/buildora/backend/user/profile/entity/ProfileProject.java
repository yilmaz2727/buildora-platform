package com.buildora.backend.user.profile.entity;

import com.buildora.backend.user.entity.UserProfile;
import jakarta.persistence.*;

@Entity @Table(name="profile_projects")
public class ProfileProject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id") private UserProfile profile;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,length=2000) private String description;
    @Column(name="role",nullable=false,length=160) private String role;
    @Column(length=500) private String technologies;
    @Column(name="github_url",length=2048) private String githubUrl;
    @Column(name="demo_url",length=2048) private String demoUrl;
    protected ProfileProject() {}
    public ProfileProject(UserProfile p,String n,String d,String r,String t,String g,String u){profile=p;name=n;description=d;role=r;technologies=t;githubUrl=g;demoUrl=u;}
    public void update(String n,String d,String r,String t,String g,String u){name=n;description=d;role=r;technologies=t;githubUrl=g;demoUrl=u;}
    public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;} public String getRole(){return role;} public String getTechnologies(){return technologies;} public String getGithubUrl(){return githubUrl;} public String getDemoUrl(){return demoUrl;} public UserProfile getProfile(){return profile;}
}
