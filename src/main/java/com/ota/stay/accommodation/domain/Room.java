package com.ota.stay.accommodation.domain;

import com.ota.stay.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "room", schema = "accommodation")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Room extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accommodation_id", nullable = false)
    private Accommodation accommodation;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int maxCapacity;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccommodationStatus status;

    public void update(String name, int capacity, int maxCapacity, String description) {
        this.name = name;
        this.capacity = capacity;
        this.maxCapacity = maxCapacity;
        this.description = description;
    }
}
