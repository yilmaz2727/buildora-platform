package com.buildora.backend.listing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateListingRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 5000) String description) {
}
