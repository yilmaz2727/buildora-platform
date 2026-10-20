package com.buildora.backend.listing.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.buildora.backend.listing.entity.Listing;

public interface ListingRepository extends JpaRepository<Listing, Long> {
}
