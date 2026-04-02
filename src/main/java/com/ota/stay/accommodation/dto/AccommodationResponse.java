package com.ota.stay.accommodation.dto;

import com.ota.stay.accommodation.domain.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class AccommodationResponse {
    private Long id;
    private String name;
    private AccommodationType type;
    private String description;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private AccommodationStatus status;
    private AccommodationSource source;

    public static AccommodationResponse from(Accommodation accommodation) {
        return AccommodationResponse.builder()
                .id(accommodation.getId())
                .name(accommodation.getName())
                .type(accommodation.getType())
                .description(accommodation.getDescription())
                .address(accommodation.getAddress())
                .latitude(accommodation.getLatitude())
                .longitude(accommodation.getLongitude())
                .status(accommodation.getStatus())
                .source(accommodation.getSource())
                .build();
    }
}
