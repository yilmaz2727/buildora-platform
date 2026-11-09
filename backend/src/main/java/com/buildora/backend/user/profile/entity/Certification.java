package com.buildora.backend.user.profile.entity;

import java.time.LocalDate;
import com.buildora.backend.user.entity.UserProfile;
import jakarta.persistence.*;

@Entity @Table(name="profile_certifications")
public class Certification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id") private UserProfile profile;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,length=200) private String issuer;
    @Column(name="issued_date",nullable=false) private LocalDate issuedDate;
    @Column(name="expires_date") private LocalDate expiresDate;
    @Column(name="credential_id",length=160) private String credentialId;
    @Column(name="verification_url",length=2048) private String verificationUrl;
    protected Certification() {}
    public Certification(UserProfile p,String n,String i,LocalDate d,LocalDate e,String c,String v){profile=p;name=n;issuer=i;issuedDate=d;expiresDate=e;credentialId=c;verificationUrl=v;}
    public void update(String n,String i,LocalDate d,LocalDate e,String c,String v){name=n;issuer=i;issuedDate=d;expiresDate=e;credentialId=c;verificationUrl=v;}
    public Long getId(){return id;} public String getName(){return name;} public String getIssuer(){return issuer;} public LocalDate getIssuedDate(){return issuedDate;} public LocalDate getExpiresDate(){return expiresDate;} public String getCredentialId(){return credentialId;} public String getVerificationUrl(){return verificationUrl;} public UserProfile getProfile(){return profile;}
}
