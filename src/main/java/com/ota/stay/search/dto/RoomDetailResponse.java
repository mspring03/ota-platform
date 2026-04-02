package com.ota.stay.search.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class RoomDetailResponse {
    private Long roomId;
    private String name;
    private int capacity;
    private int maxCapacity;
    private List<DailyRateInfo> dailyRates;

    @Getter
    @Builder
    public static class DailyRateInfo {
        private LocalDate date;
        private BigDecimal price;
        private int availableCount;
    }
}
