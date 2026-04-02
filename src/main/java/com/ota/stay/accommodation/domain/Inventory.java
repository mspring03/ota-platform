package com.ota.stay.accommodation.domain;

import com.ota.stay.common.domain.BaseEntity;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "inventory", schema = "accommodation",
        uniqueConstraints = @UniqueConstraint(columnNames = {"room_id", "date"}))
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Inventory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private int totalCount;

    @Column(nullable = false)
    private int reservedCount;

    public int getAvailableCount() {
        return totalCount - reservedCount;
    }

    public void reserve() {
        if (getAvailableCount() <= 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_INVENTORY);
        }
        this.reservedCount++;
    }

    public void cancelReservation() {
        if (this.reservedCount > 0) {
            this.reservedCount--;
        }
    }

    public void update(int totalCount) {
        this.totalCount = totalCount;
    }
}
