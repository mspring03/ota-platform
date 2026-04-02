package com.ota.stay.accommodation.service;

import com.ota.stay.accommodation.domain.Inventory;
import com.ota.stay.accommodation.domain.Room;
import com.ota.stay.accommodation.dto.InventoryRequest;
import com.ota.stay.accommodation.dto.InventoryResponse;
import com.ota.stay.accommodation.repository.InventoryRepository;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final RoomService roomService;

    @Transactional
    public InventoryResponse createInventory(Long partnerId, Long roomId, InventoryRequest request) {
        Room room = roomService.getOwnedRoom(partnerId, roomId);
        Inventory inventory = Inventory.builder()
                .room(room)
                .date(request.getDate())
                .totalCount(request.getTotalCount())
                .reservedCount(0)
                .build();
        return InventoryResponse.from(inventoryRepository.save(inventory));
    }

    @Transactional
    public InventoryResponse updateInventory(Long partnerId, Long inventoryId, InventoryRequest request) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        roomService.getOwnedRoom(partnerId, inventory.getRoom().getId());
        inventory.update(request.getTotalCount());
        return InventoryResponse.from(inventory);
    }

    public List<Inventory> getInventory(Long roomId, LocalDate startDate, LocalDate endDate) {
        return inventoryRepository.findByRoomIdAndDateBetween(roomId, startDate, endDate);
    }

    @Transactional
    public List<Inventory> lockInventory(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        return inventoryRepository.findByRoomIdAndDateBetweenForUpdate(roomId, checkIn, checkOut.minusDays(1));
    }
}
