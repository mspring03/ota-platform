package com.ota.stay.accommodation.service;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.dto.*;
import com.ota.stay.accommodation.repository.AccommodationRepository;
import com.ota.stay.accommodation.repository.AccommodationSearchRepository;
import com.ota.stay.search.dto.SearchRequest;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccommodationService {
    private final AccommodationRepository accommodationRepository;
    private final AccommodationSearchRepository searchRepository;

    @Transactional
    public AccommodationResponse createAccommodation(Long partnerId, AccommodationRequest request) {
        Accommodation accommodation = Accommodation.builder()
                .partnerId(partnerId)
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status(AccommodationStatus.ACTIVE)
                .source(AccommodationSource.DIRECT)
                .build();
        return AccommodationResponse.from(accommodationRepository.save(accommodation));
    }

    @Transactional
    public AccommodationResponse updateAccommodation(Long partnerId, Long accommodationId, AccommodationRequest request) {
        Accommodation accommodation = getOwnedAccommodation(partnerId, accommodationId);
        accommodation.update(request.getName(), request.getType(), request.getDescription(),
                request.getAddress(), request.getLatitude(), request.getLongitude());
        return AccommodationResponse.from(accommodation);
    }

    public List<AccommodationResponse> getMyAccommodations(Long partnerId) {
        return accommodationRepository.findByPartnerId(partnerId).stream()
                .map(AccommodationResponse::from)
                .toList();
    }

    public AccommodationResponse getMyAccommodation(Long partnerId, Long accommodationId) {
        return AccommodationResponse.from(getOwnedAccommodation(partnerId, accommodationId));
    }

    public Accommodation getAccommodation(Long id) {
        return accommodationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOMMODATION_NOT_FOUND));
    }

    public List<Accommodation> getActiveAccommodations() {
        return accommodationRepository.findByStatus(AccommodationStatus.ACTIVE);
    }

    public List<Accommodation> searchAccommodations(SearchRequest request) {
        return searchRepository.search(request);
    }

    @Transactional
    public Accommodation saveAccommodation(Accommodation accommodation) {
        return accommodationRepository.save(accommodation);
    }

    public Accommodation getOwnedAccommodation(Long partnerId, Long accommodationId) {
        Accommodation accommodation = getAccommodation(accommodationId);
        if (!accommodation.getPartnerId().equals(partnerId)) {
            throw new BusinessException(ErrorCode.NOT_ACCOMMODATION_OWNER);
        }
        return accommodation;
    }
}
