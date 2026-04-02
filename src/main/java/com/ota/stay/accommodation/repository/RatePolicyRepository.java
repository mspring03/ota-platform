package com.ota.stay.accommodation.repository;

import com.ota.stay.accommodation.domain.RatePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RatePolicyRepository extends JpaRepository<RatePolicy, Long> {
    List<RatePolicy> findByRoomId(Long roomId);

    @Query("SELECT r FROM RatePolicy r WHERE r.room.id = :roomId AND r.startDate <= :date AND r.endDate >= :date")
    List<RatePolicy> findByRoomIdAndDate(@Param("roomId") Long roomId, @Param("date") LocalDate date);

    @Query("SELECT r FROM RatePolicy r WHERE r.room.id = :roomId AND r.startDate <= :endDate AND r.endDate >= :startDate")
    List<RatePolicy> findByRoomIdAndDateRange(@Param("roomId") Long roomId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
