package com.ota.stay.accommodation.dto;

import com.ota.stay.accommodation.domain.RatePolicy;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class RatePolicyResponse {
    private Long id;
    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String dayOfWeek;
    private BigDecimal basePrice;
    private BigDecimal extraPersonPrice;

    public static RatePolicyResponse from(RatePolicy ratePolicy) {
        return RatePolicyResponse.builder()
                .id(ratePolicy.getId())
                .roomId(ratePolicy.getRoom().getId())
                .startDate(ratePolicy.getStartDate())
                .endDate(ratePolicy.getEndDate())
                .dayOfWeek(ratePolicy.getDayOfWeek())
                .basePrice(ratePolicy.getBasePrice())
                .extraPersonPrice(ratePolicy.getExtraPersonPrice())
                .build();
    }
}
