package com.ota.stay.accommodation.dto;

import com.ota.stay.accommodation.domain.Inventory;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class InventoryResponse {
    private Long id;
    private Long roomId;
    private LocalDate date;
    private int totalCount;
    private int reservedCount;
    private int availableCount;

    public static InventoryResponse from(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .roomId(inventory.getRoom().getId())
                .date(inventory.getDate())
                .totalCount(inventory.getTotalCount())
                .reservedCount(inventory.getReservedCount())
                .availableCount(inventory.getAvailableCount())
                .build();
    }
}
