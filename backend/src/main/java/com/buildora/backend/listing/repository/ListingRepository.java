package com.buildora.backend.listing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import com.buildora.backend.project.entity.WorkMode;

import com.buildora.backend.listing.entity.Listing;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    @Query("select l from Listing l where (l.applicationDeadline is null or l.applicationDeadline > :now) "
            + "and (:query is null or lower(l.title) like :query or lower(l.description) like :query "
            + "or lower(l.roleName) like :query) "
            + "and (:mode is null or l.workMode = :mode)")
    Page<Listing> discover(@Param("now") Instant now, @Param("query") String query,
            @Param("mode") WorkMode mode, Pageable pageable);

    @Query("select l from Listing l where l.createdBy.id = :ownerId "
            + "and (:expired = false and (l.applicationDeadline is null or l.applicationDeadline > :now) "
            + "or :expired = true and l.applicationDeadline <= :now)")
    Page<Listing> findMine(@Param("ownerId") Long ownerId, @Param("expired") boolean expired,
            @Param("now") Instant now, Pageable pageable);
}
