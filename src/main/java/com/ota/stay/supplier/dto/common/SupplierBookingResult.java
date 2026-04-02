package com.ota.stay.supplier.dto.common;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SupplierBookingResult {
    private String bookingId;
    private boolean confirmed;
}
