package com.ota.stay.accommodation.controller;

import com.ota.stay.accommodation.dto.InventoryRequest;
import com.ota.stay.accommodation.dto.InventoryResponse;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/partner")
@RequiredArgsConstructor
public class PartnerInventoryController {
    private final InventoryService inventoryService;

    @PostMapping("/rooms/{roomId}/inventory")
    public ApiResponse<InventoryResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long roomId,
            @Valid @RequestBody InventoryRequest request) {
        return ApiResponse.ok(inventoryService.createInventory(user.getId(), roomId, request));
    }

    @PutMapping("/inventory/{id}")
    public ApiResponse<InventoryResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {
        return ApiResponse.ok(inventoryService.updateInventory(user.getId(), id, request));
    }
}
