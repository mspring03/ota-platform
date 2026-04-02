package com.ota.stay.booking.controller;

import com.ota.stay.booking.service.BookingService;
import com.ota.stay.booking.service.BookingService.BookingRequest;
import com.ota.stay.booking.service.BookingService.BookingResponse;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public ApiResponse<BookingResponse> createBooking(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestBody BookingRequest request) {
        return ApiResponse.ok(bookingService.createBooking(user.getId(), request));
    }

    @GetMapping
    public ApiResponse<List<BookingResponse>> getMyBookings(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.ok(bookingService.getMyBookings(user.getId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookingResponse> getBooking(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id) {
        return ApiResponse.ok(bookingService.getBooking(user.getId(), id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<BookingResponse> cancelBooking(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id) {
        return ApiResponse.ok(bookingService.cancelBooking(user.getId(), id));
    }
}
