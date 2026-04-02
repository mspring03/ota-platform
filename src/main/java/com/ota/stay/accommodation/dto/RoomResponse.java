package com.ota.stay.accommodation.dto;

import com.ota.stay.accommodation.domain.AccommodationStatus;
import com.ota.stay.accommodation.domain.Room;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RoomResponse {
    private Long id;
    private Long accommodationId;
    private String name;
    private int capacity;
    private int maxCapacity;
    private String description;
    private AccommodationStatus status;

    public static RoomResponse from(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .accommodationId(room.getAccommodation().getId())
                .name(room.getName())
                .capacity(room.getCapacity())
                .maxCapacity(room.getMaxCapacity())
                .description(room.getDescription())
                .status(room.getStatus())
                .build();
    }
}
