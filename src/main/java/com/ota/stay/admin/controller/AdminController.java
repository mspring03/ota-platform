package com.ota.stay.admin.controller;

import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.booking.service.BookingService;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.member.service.MemberService;
import com.ota.stay.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AccommodationService accommodationService;
    private final BookingService bookingService;
    private final MemberService memberService;
    private final SupplierService supplierService;

    @GetMapping("/accommodations")
    public ApiResponse<?> getAccommodations() {
        return ApiResponse.ok(accommodationService.getActiveAccommodations());
    }

    @GetMapping("/bookings")
    public ApiResponse<?> getBookings() {
        return ApiResponse.ok(bookingService.getAllBookings());
    }

    @GetMapping("/members")
    public ApiResponse<?> getMembers() {
        return ApiResponse.ok(memberService.getAllMembers());
    }

    @GetMapping("/suppliers/{type}/products")
    public ApiResponse<?> getSupplierProducts(@PathVariable String type) {
        return ApiResponse.ok(supplierService.getProductsByType(type));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard() {
        return ApiResponse.ok(Map.of(
                "totalAccommodations", accommodationService.getActiveAccommodations().size(),
                "totalBookings", bookingService.count(),
                "totalMembers", memberService.count()
        ));
    }
}
