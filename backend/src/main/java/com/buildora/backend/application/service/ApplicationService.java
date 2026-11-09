package com.buildora.backend.application.service;

import java.sql.SQLException;
import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.application.dto.ApplicationResponse;
import com.buildora.backend.application.dto.CreateApplicationRequest;
import com.buildora.backend.application.dto.UpdateApplicationStatusRequest;
import com.buildora.backend.application.entity.Application;
import com.buildora.backend.application.entity.ApplicationStatus;
import com.buildora.backend.application.repository.ApplicationRepository;
import com.buildora.backend.common.exception.ConflictException;
import com.buildora.backend.common.exception.ForbiddenException;
import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.listing.entity.Listing;
import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.repository.UserRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ListingRepository listingRepository,
            UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ApplicationResponse create(Long listingId, CreateApplicationRequest request, String subject) {
        Listing listing = findListing(listingId);
        if (listing.isExpired(Instant.now())) {
            throw new ConflictException("Bu ilanın son başvuru tarihi geçti.");
        }
        Long applicantId = parseUserId(subject);
        if (listing.getCreatedBy().getId().equals(applicantId)) {
            throw new ForbiddenException("Kendi ilanınıza başvuramazsınız.");
        }
        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        if (applicationRepository.existsByListingIdAndApplicantId(listingId, applicantId)) {
            throw new ConflictException("Bu ilana zaten başvurdunuz.");
        }

        String message = request == null || request.message() == null ? null : request.message().trim();
        Application application = new Application(listing, applicant, message == null || message.isEmpty() ? null : message);
        try {
            return ApplicationResponse.from(applicationRepository.saveAndFlush(application));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {
                throw new ConflictException("Bu ilana zaten başvurdunuz.");
            }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> findMine(String subject, Pageable pageable) {
        return applicationRepository.findByApplicantId(parseUserId(subject), pageable)
                .map(ApplicationResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> findForListing(Long listingId, String subject, Pageable pageable) {
        Listing listing = findListing(listingId);
        if (!listing.getCreatedBy().getId().equals(parseUserId(subject))) {
            throw new ForbiddenException("Bu ilanın başvurularını görme yetkiniz yok.");
        }
        return applicationRepository.findByListingId(listingId, pageable)
                .map(ApplicationResponse::from);
    }

    @Transactional
    public ApplicationResponse updateStatus(
            Long applicationId, UpdateApplicationStatusRequest request, String subject) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Başvuru bulunamadı."));
        if (!application.getListing().getCreatedBy().getId().equals(parseUserId(subject))) {
            throw new ForbiddenException("Bu başvurunun durumunu değiştirme yetkiniz yok.");
        }

        ApplicationStatus status = ApplicationStatus.valueOf(request.status());
        if (applicationRepository.updateStatusIfPending(applicationId, status, Instant.now()) == 0) {
            throw new ConflictException("Sonuçlandırılmış başvurunun durumu değiştirilemez.");
        }
        return ApplicationResponse.from(applicationRepository.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Başvuru bulunamadı.")));
    }

    private Listing findListing(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("İlan bulunamadı."));
    }

    private Long parseUserId(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }
}
