package com.ota.stay.supplier.dto.a;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@NoArgsConstructor
public class SupplierADetail {
    private String hotelId;
    private String hotelName;
    private List<RoomInfo> roomTypes;

    @Getter
    @NoArgsConstructor
    public static class RoomInfo {
        private String roomTypeId;
        private String roomTypeName;
        private int standardOccupancy;
        private int maxOccupancy;
        private List<RateInfo> rates;
    }

    @Getter
    @NoArgsConstructor
    public static class RateInfo {
        private String stayDate;
        private BigDecimal amount;
        private int remainingRooms;
    }
}
