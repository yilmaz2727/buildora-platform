package com.buildora.backend.listing.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.ForbiddenException;
import com.buildora.backend.common.exception.ConflictException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.common.exception.BadRequestException;
import com.buildora.backend.listing.dto.CreateListingRequest;
import com.buildora.backend.listing.dto.ListingResponse;
import com.buildora.backend.listing.entity.Listing;
import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.repository.UserRepository;
import com.buildora.backend.application.repository.ApplicationRepository;
import com.buildora.backend.project.entity.Project;
import com.buildora.backend.project.entity.WorkMode;
import com.buildora.backend.project.repository.ProjectRepository;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final ProjectRepository projectRepository;

    public ListingService(
            ListingRepository listingRepository,
            UserRepository userRepository,
            ApplicationRepository applicationRepository,
            ProjectRepository projectRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ListingResponse create(CreateListingRequest request, String subject) {
        User creator = userRepository.findById(parseUserId(subject))
                .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        Listing listing = new Listing(request.title().trim(), request.description().trim(), creator);
        applyDetails(listing, request, creator.getId(), null);
        return ListingResponse.from(listingRepository.saveAndFlush(listing));
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> findAll(Pageable pageable, String query, WorkMode mode) {
        String search = query == null || query.trim().isEmpty() ? null
                : "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
        return listingRepository.discover(Instant.now(), search, mode, pageable).map(ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> findMine(Pageable pageable, String subject, boolean expired) {
        return listingRepository.findMine(parseUserId(subject), expired, Instant.now(), pageable)
                .map(ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public ListingResponse findById(Long id) {
        return ListingResponse.from(findListing(id));
    }

    @Transactional
    public ListingResponse update(Long id, CreateListingRequest request, String subject) {
        Listing listing = findListing(id);
        requireOwner(listing, subject);
        if (!isLegacyPayload(request)) {
            applyDetails(listing, request, parseUserId(subject), listing.getApplicationDeadline());
        }
        listing.update(request.title().trim(), request.description().trim());
        return ListingResponse.from(listingRepository.saveAndFlush(listing));
    }

    private boolean isLegacyPayload(CreateListingRequest request) {
        return request.projectId() == null && request.roleName() == null
                && request.responsibilities() == null && request.expectations() == null
                && request.technologies() == null && request.workMode() == null
                && request.city() == null && request.weeklyHours() == null
                && request.applicationDeadline() == null;
    }

    @Transactional
    public void delete(Long id, String subject) {
        Listing listing = findListing(id);
        requireOwner(listing, subject);
        if (applicationRepository.existsByListingId(id)) {
            throw new ConflictException("Başvurusu bulunan ilan silinemez.");
        }
        try {
            listingRepository.delete(listing);
            listingRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Başvurusu bulunan ilan silinemez.");
        }
    }

    private Listing findListing(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("İlan bulunamadı."));
    }

    private void applyDetails(Listing listing, CreateListingRequest request, Long ownerId, Instant currentDeadline) {
        Instant deadline = request.applicationDeadline();
        if (deadline != null && !deadline.isAfter(Instant.now())
                && (currentDeadline == null || !deadline.equals(currentDeadline))) {
            throw new BadRequestException("Son başvuru tarihi gelecekte olmalıdır.");
        }
        if (request.weeklyHours() != null && (request.weeklyHours() < 1 || request.weeklyHours() > 80)) {
            throw new BadRequestException("Haftalık süre 1-80 saat arasında olmalıdır.");
        }
        String city = optional(request.city());
        if (request.workMode() == WorkMode.REMOTE) city = null;
        if ((request.workMode() == WorkMode.OFFICE || request.workMode() == WorkMode.HYBRID) && city == null) {
            throw new BadRequestException("Yerinde ve hibrit çalışma için şehir gereklidir.");
        }
        Project project = null;
        if (request.projectId() != null) {
            project = projectRepository.findByIdAndOwnerIdAndWorkStatus(request.projectId(), ownerId,
                    com.buildora.backend.project.entity.ProjectStatus.DRAFT)
                    .orElseThrow(() -> new BadRequestException("Seçilen proje size ait değil veya bulunamadı."));
        }
        listing.updateDetails(project, optional(request.roleName()), optional(request.responsibilities()),
                optional(request.expectations()), cleanItems(request.technologies()), request.workMode(),
                city, request.weeklyHours(), deadline);
    }

    private List<String> cleanItems(List<String> input) {
        if (input == null) return List.of();
        List<String> values = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String raw : input) {
            String value = optional(raw);
            if (value == null || value.length() > 50) {
                throw new BadRequestException("Teknolojiler boş olamaz ve en fazla 50 karakter olmalıdır.");
            }
            if (seen.add(value.toLowerCase(Locale.forLanguageTag("tr-TR")))) values.add(value);
        }
        return values;
    }

    private String optional(String raw) {
        return raw == null || raw.trim().isEmpty() ? null : raw.trim();
    }

    private void requireOwner(Listing listing, String subject) {
        if (!listing.getCreatedBy().getId().equals(parseUserId(subject))) {
            throw new ForbiddenException("Bu ilanı değiştirme yetkiniz yok.");
        }
    }

    private Long parseUserId(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }
}
