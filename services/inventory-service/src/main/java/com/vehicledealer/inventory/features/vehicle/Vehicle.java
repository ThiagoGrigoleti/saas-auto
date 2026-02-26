package com.vehicledealer.inventory.features.vehicle;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.vehicledealer.inventory.common.entity.TenantAware;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
@Audited
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Vehicle extends TenantAware {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String make;

    @Column(nullable = false)
    private String model;

    private String version;

    @Column(name = "manufacturing_year", nullable = false)
    private Integer manufacturingYear;

    @Column(name = "model_year", nullable = false)
    private Integer modelYear;

    private String color;
    private String fuelType;
    private String transmission;
    private Integer mileage;

    @Column(unique = true)
    private String plate;

    @Column(unique = true)
    private String chassis;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "acquisition_cost")
    private BigDecimal acquisitionCost;

    @Column(name = "estimated_recon_cost")
    private BigDecimal estimatedReconCost;

    @Column(name = "real_recon_cost")
    private BigDecimal realReconCost;

    @Column(name = "acquisition_date")
    private LocalDate acquisitionDate;

    @Column(name = "target_sale_date")
    private LocalDate targetSaleDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_classification")
    private InventoryClassification classification;

    @Column(name = "market_days_supply")
    private Integer marketDaysSupply;

    @Column(name = "market_average_price")
    private BigDecimal marketAveragePrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;

    @NotAudited
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> integrationData = new HashMap<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum VehicleStatus {
        AVAILABLE,
        RESERVED,
        SOLD,
        MAINTENANCE,
        IN_TRANSIT
    }

    public enum InventoryClassification {
        PLATINUM,
        GOLD,
        SILVER,
        BRONZE,
        SCRAP
    }
}
