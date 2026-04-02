package com.ota.stay.supplier.client.a;

import com.ota.stay.supplier.dto.a.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "supplier-a", url = "${supplier.clients.supplier-a.base-url}")
public interface SupplierAFeignClient {

    @GetMapping("/api/hotels/{hotelId}")
    SupplierADetail getHotelDetail(
            @PathVariable String hotelId,
            @RequestParam String checkIn,
            @RequestParam String checkOut);

    @PostMapping("/api/reservations")
    SupplierABookingResponse createReservation(@RequestBody SupplierABookingRequest request);
}
