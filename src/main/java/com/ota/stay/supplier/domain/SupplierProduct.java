package com.ota.stay.supplier.domain;

import com.ota.stay.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "supplier_product", schema = "supplier",
        uniqueConstraints = @UniqueConstraint(columnNames = {"supplier_type", "external_id"}))
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SupplierProduct extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "supplier_type", nullable = false)
    private String supplierType;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(nullable = false)
    private Long accommodationId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> rawData;

    public void updateRawData(Map<String, Object> rawData) {
        this.rawData = rawData;
    }
}
