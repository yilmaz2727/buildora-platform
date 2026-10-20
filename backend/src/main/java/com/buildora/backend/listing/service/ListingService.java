package com.buildora.backend.listing.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.common.exception.NotFoundException;
import com.buildora.backend.common.exception.ForbiddenException;
import com.buildora.backend.common.exception.ConflictException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.listing.dto.CreateListingRequest;
import com.buildora.backend.listing.dto.ListingResponse;
import com.buildora.backend.listing.entity.Listing;
import com.buildora.backend.listing.repository.ListingRepository;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.repository.UserRepository;
import com.buildora.backend.application.repository.ApplicationRepository;

@Service
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    public ListingService(
            ListingRepository listingRepository,
            UserRepository userRepository,
            ApplicationRepository applicationRepository) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public ListingResponse create(CreateListingRequest request, String subject) {
        User creator = userRepository.findById(parseUserId(subject))
                .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        Listing listing = new Listing(request.title().trim(), request.description().trim(), creator);
        return ListingResponse.from(listingRepository.saveAndFlush(listing));
    }

    @Transactional(readOnly = true)
    public Page<ListingResponse> findAll(Pageable pageable) {
        return listingRepository.findAll(pageable).map(ListingResponse::from);
    }

    @Transactional(readOnly = true)
    public ListingResponse findById(Long id) {
        return ListingResponse.from(findListing(id));
    }

    @Transactional
    public ListingResponse update(Long id, CreateListingRequest request, String subject) {
        Listing listing = findListing(id);
        requireOwner(listing, subject);
        listing.update(request.title().trim(), request.description().trim());
        return ListingResponse.from(listingRepository.saveAndFlush(listing));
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
