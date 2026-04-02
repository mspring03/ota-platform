package com.ota.stay.search.service;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.accommodation.service.RoomService;
import com.ota.stay.search.dto.RoomDetailResponse;
import com.ota.stay.search.dto.SearchRequest;
import com.ota.stay.search.dto.SearchResponse;
import com.ota.stay.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {
    private final AccommodationService accommodationService;
    private final RoomService roomService;
    private final RatePolicyService ratePolicyService;
    private final InventoryService inventoryService;
    private final SupplierService supplierService;

    public List<SearchResponse> search(SearchRequest request) {
        return accommodationService.searchAccommodations(request).stream()
                .map(SearchResponse::from)
                .toList();
    }

    public SearchResponse getAccommodationDetail(Long id) {
        return SearchResponse.from(accommodationService.getAccommodation(id));
    }

    public List<RoomDetailResponse> getRoomDetails(Long accommodationId, LocalDate checkIn, LocalDate checkOut) {
        Accommodation accommodation = accommodationService.getAccommodation(accommodationId);

        if (accommodation.getSource() == AccommodationSource.SUPPLIER) {
            return supplierService.getRoomDetails(accommodationId, checkIn, checkOut);
        }

        return roomService.getRoomsByAccommodation(accommodationId).stream()
                .filter(room -> room.getStatus() == AccommodationStatus.ACTIVE)
                .map(room -> buildRoomDetail(room, checkIn, checkOut))
                .toList();
    }

    private RoomDetailResponse buildRoomDetail(Room room, LocalDate checkIn, LocalDate checkOut) {
        LocalDate lastNight = checkOut.minusDays(1);
        List<Inventory> inventories = inventoryService.getInventory(room.getId(), checkIn, lastNight);
        List<RatePolicy> rates = ratePolicyService.getRatePolicies(room.getId(), checkIn, lastNight);

        List<RoomDetailResponse.DailyRateInfo> dailyRates = checkIn.datesUntil(checkOut)
                .map(date -> RoomDetailResponse.DailyRateInfo.builder()
                        .date(date)
                        .price(ratePolicyService.getPriceForDate(rates, date))
                        .availableCount(inventories.stream()
                                .filter(inv -> inv.getDate().equals(date))
                                .mapToInt(Inventory::getAvailableCount)
                                .findFirst()
                                .orElse(0))
                        .build())
                .toList();

        return RoomDetailResponse.builder()
                .roomId(room.getId())
                .name(room.getName())
                .capacity(room.getCapacity())
                .maxCapacity(room.getMaxCapacity())
                .dailyRates(dailyRates)
                .build();
    }
}
