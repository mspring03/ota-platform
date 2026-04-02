package com.ota.stay.supplier.dto.a;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SupplierABookingRequest {
    private String hotelId;
    private String roomTypeId;
    private String checkInDate;
    private String checkOutDate;
    private int numberOfGuests;
}
