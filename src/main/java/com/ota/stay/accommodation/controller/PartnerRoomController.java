package com.ota.stay.accommodation.controller;

import com.ota.stay.accommodation.dto.RoomRequest;
import com.ota.stay.accommodation.dto.RoomResponse;
import com.ota.stay.accommodation.service.RoomService;
import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.common.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/partner")
@RequiredArgsConstructor
public class PartnerRoomController {
    private final RoomService roomService;

    @PostMapping("/accommodations/{accommodationId}/rooms")
    public ApiResponse<RoomResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long accommodationId,
            @Valid @RequestBody RoomRequest request) {
        return ApiResponse.ok(roomService.createRoom(user.getId(), accommodationId, request));
    }

    @PutMapping("/rooms/{id}")
    public ApiResponse<RoomResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {
        return ApiResponse.ok(roomService.updateRoom(user.getId(), id, request));
    }

    @DeleteMapping("/rooms/{id}")
    public ApiResponse<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id) {
        roomService.deleteRoom(user.getId(), id);
        return ApiResponse.ok();
    }
}
