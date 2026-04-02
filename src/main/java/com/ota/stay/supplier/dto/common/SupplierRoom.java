package com.ota.stay.supplier.dto.common;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class SupplierRoom {
    private String roomId;
    private String name;
    private int capacity;
    private int maxCapacity;
    private List<SupplierDailyRate> dailyRates;
}
