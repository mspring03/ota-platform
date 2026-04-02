package com.ota.stay.search.dto;

import com.ota.stay.accommodation.domain.AccommodationType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class SearchRequest {
    private String address;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Integer guestCount;
    private AccommodationType type;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}
