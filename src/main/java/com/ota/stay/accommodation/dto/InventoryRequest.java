package com.ota.stay.accommodation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class InventoryRequest {
    @NotNull
    private LocalDate date;
    @Min(0)
    private int totalCount;
}
