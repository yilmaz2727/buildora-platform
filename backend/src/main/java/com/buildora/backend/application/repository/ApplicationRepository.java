package com.buildora.backend.application.repository;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.buildora.backend.application.entity.Application;
import com.buildora.backend.application.entity.ApplicationStatus;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByListingIdAndApplicantId(Long listingId, Long applicantId);

    boolean existsByListingId(Long listingId);

    Page<Application> findByApplicantId(Long applicantId, Pageable pageable);

    Page<Application> findByListingId(Long listingId, Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Application a set a.status = :status, a.updatedAt = :updatedAt "
            + "where a.id = :id and a.status = com.buildora.backend.application.entity.ApplicationStatus.PENDING")
    int updateStatusIfPending(
            @Param("id") Long id,
            @Param("status") ApplicationStatus status,
            @Param("updatedAt") Instant updatedAt);
}
