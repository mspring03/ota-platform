package com.ota.stay.search.dto;

import com.ota.stay.accommodation.domain.Accommodation;
import com.ota.stay.accommodation.domain.AccommodationSource;
import com.ota.stay.accommodation.domain.AccommodationType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SearchResponse {
    private Long id;
    private String name;
    private AccommodationType type;
    private String address;
    private AccommodationSource source;
    private String description;

    public static SearchResponse from(Accommodation accommodation) {
        return SearchResponse.builder()
                .id(accommodation.getId())
                .name(accommodation.getName())
                .type(accommodation.getType())
                .address(accommodation.getAddress())
                .source(accommodation.getSource())
                .description(accommodation.getDescription())
                .build();
    }
}
