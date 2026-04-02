package com.ota.stay.accommodation.controller;

import com.ota.stay.accommodation.dto.RatePolicyRequest;
import com.ota.stay.accommodation.dto.RatePolicyResponse;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/partner")
@RequiredArgsConstructor
public class PartnerRateController {
    private final RatePolicyService ratePolicyService;

    @PostMapping("/rooms/{roomId}/rates")
    public ApiResponse<RatePolicyResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long roomId,
            @Valid @RequestBody RatePolicyRequest request) {
        return ApiResponse.ok(ratePolicyService.createRatePolicy(user.getId(), roomId, request));
    }

    @PutMapping("/rates/{id}")
    public ApiResponse<RatePolicyResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody RatePolicyRequest request) {
        return ApiResponse.ok(ratePolicyService.updateRatePolicy(user.getId(), id, request));
    }
}
