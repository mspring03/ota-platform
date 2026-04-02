package com.ota.stay.supplier.client.a;

import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import com.ota.stay.supplier.client.SupplierClient;
import com.ota.stay.supplier.dto.a.*;
import com.ota.stay.supplier.dto.common.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SupplierAClientAdapter implements SupplierClient {
    private final SupplierAFeignClient feignClient;

    @Override
    public String getType() {
        return "SUPPLIER_A";
    }

    @Override
    public List<SupplierRoom> getDetail(String externalId, LocalDate checkIn, LocalDate checkOut) {
        try {
            SupplierADetail detail = feignClient.getHotelDetail(externalId, checkIn.toString(), checkOut.toString());
            return detail.getRoomTypes().stream()
                    .map(room -> SupplierRoom.builder()
                            .roomId(room.getRoomTypeId())
                            .name(room.getRoomTypeName())
                            .capacity(room.getStandardOccupancy())
                            .maxCapacity(room.getMaxOccupancy())
                            .dailyRates(room.getRates().stream()
                                    .map(rate -> SupplierDailyRate.builder()
                                            .date(LocalDate.parse(rate.getStayDate()))
                                            .price(rate.getAmount())
                                            .availableCount(rate.getRemainingRooms())
                                            .build())
                                    .toList())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.error("Supplier A getDetail error: {}", e.getMessage());
            throw new BusinessException(ErrorCode.SUPPLIER_API_ERROR);
        }
    }

    @Override
    public SupplierBookingResult book(String externalId, String roomId, LocalDate checkIn, LocalDate checkOut, int guestCount) {
        try {
            SupplierABookingRequest request = SupplierABookingRequest.builder()
                    .hotelId(externalId)
                    .roomTypeId(roomId)
                    .checkInDate(checkIn.toString())
                    .checkOutDate(checkOut.toString())
                    .numberOfGuests(guestCount)
                    .build();
            SupplierABookingResponse response = feignClient.createReservation(request);
            return SupplierBookingResult.builder()
                    .bookingId(response.getConfirmationNumber())
                    .confirmed("CONFIRMED".equals(response.getBookingStatus()))
                    .build();
        } catch (Exception e) {
            log.error("Supplier A book error: {}", e.getMessage());
            throw new BusinessException(ErrorCode.SUPPLIER_API_ERROR);
        }
    }

}
