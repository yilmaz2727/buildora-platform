package com.buildora.backend.listing.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import com.buildora.backend.project.entity.WorkMode;

import com.buildora.backend.listing.dto.CreateListingRequest;
import com.buildora.backend.listing.dto.ListingResponse;
import com.buildora.backend.listing.service.ListingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    public ResponseEntity<ListingResponse> create(
            @Valid @RequestBody CreateListingRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingService.create(request, authentication.getName()));
    }

    @GetMapping
    public Page<ListingResponse> findAll(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) WorkMode workMode) {
        return listingService.findAll(pageable, query, workMode);
    }

    @GetMapping("/mine")
    public Page<ListingResponse> mine(
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(defaultValue = "false") boolean expired,
            Authentication authentication) {
        return listingService.findMine(pageable, authentication.getName(), expired);
    }

    @GetMapping("/{id}")
    public ListingResponse findById(@PathVariable Long id) {
        return listingService.findById(id);
    }

    @PutMapping("/{id}")
    public ListingResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CreateListingRequest request,
            Authentication authentication) {
        return listingService.update(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        listingService.delete(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
