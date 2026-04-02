package com.ota.stay.accommodation.repository;

import com.ota.stay.accommodation.domain.Accommodation;
import com.ota.stay.accommodation.domain.AccommodationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {
    List<Accommodation> findByPartnerId(Long partnerId);
    List<Accommodation> findByStatus(AccommodationStatus status);
}
