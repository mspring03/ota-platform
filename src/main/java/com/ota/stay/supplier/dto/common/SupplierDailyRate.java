package com.ota.stay.supplier.dto.common;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class SupplierDailyRate {
    private LocalDate date;
    private BigDecimal price;
    private int availableCount;
}
