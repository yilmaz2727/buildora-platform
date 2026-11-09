package com.buildora.backend.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.buildora.backend.user.profile.dto.*;
import com.buildora.backend.user.profile.dto.ProfileEntryResponses.*;
import com.buildora.backend.user.service.UserService;

@RestController
@RequestMapping("/api/users/me/profile")
public class ProfileEntryController {
    private final UserService service;
    public ProfileEntryController(UserService service){this.service=service;}
    @PostMapping("/education") public ResponseEntity<EducationResponse> addEducation(@Valid @RequestBody EducationRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(EducationResponse.from(service.addEducation(r,a.getName())));}
    @PutMapping("/education/{id}") public EducationResponse updateEducation(@PathVariable Long id,@Valid @RequestBody EducationRequest r,Authentication a){return EducationResponse.from(service.updateEducation(id,r,a.getName()));}
    @DeleteMapping("/education/{id}") public ResponseEntity<Void> deleteEducation(@PathVariable Long id,Authentication a){service.deleteEducation(id,a.getName());return ResponseEntity.noContent().build();}
    @PostMapping("/experience") public ResponseEntity<ExperienceResponse> addExperience(@Valid @RequestBody ExperienceRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(ExperienceResponse.from(service.addExperience(r,a.getName())));}
    @PutMapping("/experience/{id}") public ExperienceResponse updateExperience(@PathVariable Long id,@Valid @RequestBody ExperienceRequest r,Authentication a){return ExperienceResponse.from(service.updateExperience(id,r,a.getName()));}
    @DeleteMapping("/experience/{id}") public ResponseEntity<Void> deleteExperience(@PathVariable Long id,Authentication a){service.deleteExperience(id,a.getName());return ResponseEntity.noContent().build();}
    @PostMapping("/projects") public ResponseEntity<ProjectResponse> addProject(@Valid @RequestBody ProjectRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(ProjectResponse.from(service.addProject(r,a.getName())));}
    @PutMapping("/projects/{id}") public ProjectResponse updateProject(@PathVariable Long id,@Valid @RequestBody ProjectRequest r,Authentication a){return ProjectResponse.from(service.updateProject(id,r,a.getName()));}
    @DeleteMapping("/projects/{id}") public ResponseEntity<Void> deleteProject(@PathVariable Long id,Authentication a){service.deleteProject(id,a.getName());return ResponseEntity.noContent().build();}
    @PostMapping("/certifications") public ResponseEntity<CertificationResponse> addCertification(@Valid @RequestBody CertificationRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(CertificationResponse.from(service.addCertification(r,a.getName())));}
    @PutMapping("/certifications/{id}") public CertificationResponse updateCertification(@PathVariable Long id,@Valid @RequestBody CertificationRequest r,Authentication a){return CertificationResponse.from(service.updateCertification(id,r,a.getName()));}
    @DeleteMapping("/certifications/{id}") public ResponseEntity<Void> deleteCertification(@PathVariable Long id,Authentication a){service.deleteCertification(id,a.getName());return ResponseEntity.noContent().build();}
}
