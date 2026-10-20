package com.buildora.backend.listing.dto;

import java.time.Instant;

import com.buildora.backend.listing.entity.Listing;

public record ListingResponse(
        Long id,
        String title,
        String description,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt) {

    public static ListingResponse from(Listing listing) {
        return new ListingResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getCreatedBy().getId(),
                listing.getCreatedAt(),
                listing.getUpdatedAt());
    }
}
