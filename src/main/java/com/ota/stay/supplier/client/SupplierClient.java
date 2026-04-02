package com.ota.stay.supplier.client;

import com.ota.stay.supplier.dto.common.*;

import java.time.LocalDate;
import java.util.List;

public interface SupplierClient {
    String getType();
    List<SupplierRoom> getDetail(String externalId, LocalDate checkIn, LocalDate checkOut);
    SupplierBookingResult book(String externalId, String roomId, LocalDate checkIn, LocalDate checkOut, int guestCount);
}
