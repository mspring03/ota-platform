package com.ota.stay.accommodation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RoomRequest {
    @NotBlank
    private String name;
    @Min(1)
    private int capacity;
    @Min(1)
    private int maxCapacity;
    private String description;
}
