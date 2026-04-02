package com.ota.stay.accommodation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class RatePolicyRequest {
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    private String dayOfWeek;
    @NotNull @Positive
    private BigDecimal basePrice;
    @NotNull
    private BigDecimal extraPersonPrice;
}
