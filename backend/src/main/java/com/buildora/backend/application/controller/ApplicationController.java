package com.buildora.backend.application.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildora.backend.application.dto.ApplicationResponse;
import com.buildora.backend.application.dto.CreateApplicationRequest;
import com.buildora.backend.application.dto.UpdateApplicationStatusRequest;
import com.buildora.backend.application.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/listings/{listingId}/applications")
    public ResponseEntity<ApplicationResponse> create(
            @PathVariable Long listingId,
            @Valid @RequestBody(required = false) CreateApplicationRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.create(listingId, request, authentication.getName()));
    }

    @GetMapping("/users/me/applications")
    public Page<ApplicationResponse> findMine(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication) {
        return applicationService.findMine(authentication.getName(), pageable);
    }

    @GetMapping("/listings/{listingId}/applications")
    public Page<ApplicationResponse> findForListing(
            @PathVariable Long listingId,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication) {
        return applicationService.findForListing(listingId, authentication.getName(), pageable);
    }

    @PatchMapping("/applications/{applicationId}/status")
    public ApplicationResponse updateStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request,
            Authentication authentication) {
        return applicationService.updateStatus(applicationId, request, authentication.getName());
    }
}
