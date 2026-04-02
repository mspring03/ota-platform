package com.ota.stay.search.controller;

import com.ota.stay.common.dto.ApiResponse;
import com.ota.stay.search.dto.RoomDetailResponse;
import com.ota.stay.search.dto.SearchRequest;
import com.ota.stay.search.dto.SearchResponse;
import com.ota.stay.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping("/accommodations")
    public ApiResponse<List<SearchResponse>> search(@ModelAttribute SearchRequest request) {
        return ApiResponse.ok(searchService.search(request));
    }

    @GetMapping("/accommodations/{id}")
    public ApiResponse<SearchResponse> getDetail(@PathVariable Long id) {
        return ApiResponse.ok(searchService.getAccommodationDetail(id));
    }

    @GetMapping("/accommodations/{id}/rooms")
    public ApiResponse<List<RoomDetailResponse>> getRooms(
            @PathVariable Long id,
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut) {
        return ApiResponse.ok(searchService.getRoomDetails(id, checkIn, checkOut));
    }
}
