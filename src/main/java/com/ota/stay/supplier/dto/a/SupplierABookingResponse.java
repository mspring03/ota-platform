package com.ota.stay.supplier.dto.a;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SupplierABookingResponse {
    private String confirmationNumber;
    private String bookingStatus;
}
