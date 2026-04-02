package com.ota.stay.supplier.repository;

import com.ota.stay.supplier.domain.SupplierProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {
    Optional<SupplierProduct> findBySupplierTypeAndExternalId(String supplierType, String externalId);
    Optional<SupplierProduct> findByAccommodationId(Long accommodationId);
    List<SupplierProduct> findBySupplierType(String supplierType);
}
