package com.ota.stay.accommodation.dto;

import com.ota.stay.accommodation.domain.AccommodationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class AccommodationRequest {
    @NotBlank
    private String name;
    @NotNull
    private AccommodationType type;
    private String description;
    @NotBlank
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
}
