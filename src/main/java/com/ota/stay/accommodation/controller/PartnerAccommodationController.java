package com.ota.stay.accommodation.controller;

import com.ota.stay.accommodation.dto.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partner/accommodations")
@RequiredArgsConstructor
public class PartnerAccommodationController {
    private final AccommodationService accommodationService;

    @PostMapping
    public ApiResponse<AccommodationResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody AccommodationRequest request) {
        return ApiResponse.ok(accommodationService.createAccommodation(user.getId(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AccommodationResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody AccommodationRequest request) {
        return ApiResponse.ok(accommodationService.updateAccommodation(user.getId(), id, request));
    }

    @GetMapping
    public ApiResponse<List<AccommodationResponse>> getAll(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.ok(accommodationService.getMyAccommodations(user.getId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<AccommodationResponse> get(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id) {
        return ApiResponse.ok(accommodationService.getMyAccommodation(user.getId(), id));
    }
}
