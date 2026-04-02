package com.ota.stay.supplier.service;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import com.ota.stay.search.dto.RoomDetailResponse;
import com.ota.stay.supplier.client.SupplierClient;
import com.ota.stay.supplier.domain.SupplierProduct;
import com.ota.stay.supplier.dto.common.SupplierBookingResult;
import com.ota.stay.supplier.dto.common.SupplierCallbackPayload;
import com.ota.stay.supplier.dto.common.SupplierCallbackPayload.EventType;
import com.ota.stay.supplier.dto.common.SupplierRoom;
import com.ota.stay.supplier.repository.SupplierProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService {
    private final List<SupplierClient> supplierClients;
    private final SupplierProductRepository supplierProductRepository;
    private final AccommodationService accommodationService;

    @Transactional
    public void handleCallback(String supplierType, SupplierCallbackPayload payload) {
        EventType eventType = EventType.valueOf(payload.getEventType());
        switch (eventType) {
            case CREATED -> handleCreated(supplierType, payload);
            case UPDATED -> handleUpdated(supplierType, payload);
            case DELETED -> handleDeleted(supplierType, payload);
        }
    }

    private void handleCreated(String supplierType, SupplierCallbackPayload payload) {
        if (supplierProductRepository.findBySupplierTypeAndExternalId(supplierType, payload.getExternalId()).isPresent()) {
            log.warn("Product already exists: {} - {}", supplierType, payload.getExternalId());
            return;
        }

        Accommodation accommodation = Accommodation.builder()
                .partnerId(0L)
                .name(payload.getName())
                .type(AccommodationType.valueOf(payload.getType()))
                .address(payload.getAddress())
                .description(payload.getDescription())
                .status(AccommodationStatus.ACTIVE)
                .source(AccommodationSource.SUPPLIER)
                .build();
        accommodation = accommodationService.saveAccommodation(accommodation);

        supplierProductRepository.save(SupplierProduct.builder()
                .supplierType(supplierType)
                .externalId(payload.getExternalId())
                .accommodationId(accommodation.getId())
                .build());

        log.info("Supplier product created: {} - {}", supplierType, payload.getExternalId());
    }

    private void handleUpdated(String supplierType, SupplierCallbackPayload payload) {
        SupplierProduct product = supplierProductRepository
                .findBySupplierTypeAndExternalId(supplierType, payload.getExternalId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOMMODATION_NOT_FOUND));

        Accommodation accommodation = accommodationService.getAccommodation(product.getAccommodationId());
        accommodation.update(payload.getName(), AccommodationType.valueOf(payload.getType()),
                payload.getDescription(), payload.getAddress(), null, null);

        log.info("Supplier product updated: {} - {}", supplierType, payload.getExternalId());
    }

    private void handleDeleted(String supplierType, SupplierCallbackPayload payload) {
        supplierProductRepository.findBySupplierTypeAndExternalId(supplierType, payload.getExternalId())
                .ifPresent(product -> {
                    supplierProductRepository.delete(product);
                    log.info("Supplier product deleted: {} - {}", supplierType, payload.getExternalId());
                });
    }

    public List<RoomDetailResponse> getRoomDetails(Long accommodationId, LocalDate checkIn, LocalDate checkOut) {
        SupplierProduct product = getProduct(accommodationId);
        SupplierClient client = getClient(product.getSupplierType());

        List<SupplierRoom> rooms = client.getDetail(product.getExternalId(), checkIn, checkOut);
        return rooms.stream()
                .map(room -> RoomDetailResponse.builder()
                        .roomId(Long.parseLong(room.getRoomId()))
                        .name(room.getName())
                        .capacity(room.getCapacity())
                        .maxCapacity(room.getMaxCapacity())
                        .dailyRates(room.getDailyRates().stream()
                                .map(rate -> RoomDetailResponse.DailyRateInfo.builder()
                                        .date(rate.getDate())
                                        .price(rate.getPrice())
                                        .availableCount(rate.getAvailableCount())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    public boolean book(Long accommodationId, String roomId, LocalDate checkIn, LocalDate checkOut, int guestCount) {
        SupplierProduct product = getProduct(accommodationId);
        SupplierClient client = getClient(product.getSupplierType());

        SupplierBookingResult result = client.book(product.getExternalId(), roomId, checkIn, checkOut, guestCount);
        return result.isConfirmed();
    }

    public List<SupplierProduct> getProductsByType(String type) {
        return supplierProductRepository.findBySupplierType(type);
    }

    private SupplierProduct getProduct(Long accommodationId) {
        return supplierProductRepository.findByAccommodationId(accommodationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOMMODATION_NOT_FOUND));
    }

    private SupplierClient getClient(String supplierType) {
        return supplierClients.stream()
                .filter(c -> c.getType().equals(supplierType))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.SUPPLIER_API_ERROR));
    }
}
