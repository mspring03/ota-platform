package com.ota.stay.accommodation.service;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.dto.RoomRequest;
import com.ota.stay.accommodation.dto.RoomResponse;
import com.ota.stay.accommodation.repository.RoomRepository;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomService {
    private final RoomRepository roomRepository;
    private final AccommodationService accommodationService;

    @Transactional
    public RoomResponse createRoom(Long partnerId, Long accommodationId, RoomRequest request) {
        Accommodation accommodation = accommodationService.getOwnedAccommodation(partnerId, accommodationId);
        Room room = Room.builder()
                .accommodation(accommodation)
                .name(request.getName())
                .capacity(request.getCapacity())
                .maxCapacity(request.getMaxCapacity())
                .description(request.getDescription())
                .status(AccommodationStatus.ACTIVE)
                .build();
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateRoom(Long partnerId, Long roomId, RoomRequest request) {
        Room room = getOwnedRoom(partnerId, roomId);
        room.update(request.getName(), request.getCapacity(), request.getMaxCapacity(), request.getDescription());
        return RoomResponse.from(room);
    }

    @Transactional
    public void deleteRoom(Long partnerId, Long roomId) {
        Room room = getOwnedRoom(partnerId, roomId);
        roomRepository.delete(room);
    }

    public Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ROOM_NOT_FOUND));
    }

    public List<Room> getRoomsByAccommodation(Long accommodationId) {
        return roomRepository.findByAccommodationId(accommodationId);
    }

    public Room getOwnedRoom(Long partnerId, Long roomId) {
        Room room = getRoom(roomId);
        if (!room.getAccommodation().getPartnerId().equals(partnerId)) {
            throw new BusinessException(ErrorCode.NOT_ACCOMMODATION_OWNER);
        }
        return room;
    }
}
