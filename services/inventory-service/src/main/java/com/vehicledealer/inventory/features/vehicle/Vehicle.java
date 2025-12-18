package com.vehicledealer.inventory.features.vehicle;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // --- Basic Info ---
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

    // --- Financial Intelligence (Velocity/ROI) ---

    @Column(nullable = false)
    private BigDecimal price; // Retail Price (Price to Market)

    @Column(name = "acquisition_cost")
    private BigDecimal acquisitionCost; // Custo de Compra

    @Column(name = "estimated_recon_cost")
    private BigDecimal estimatedReconCost; // Orçamento de Preparação

    @Column(name = "real_recon_cost")
    private BigDecimal realReconCost; // Custo Real de Preparação (Feed from Recon)

    @Column(name = "acquisition_date")
    private LocalDate acquisitionDate; // "Start of Risk" - Holding Cost Timer

    @Column(name = "target_sale_date")
    private LocalDate targetSaleDate; // Velocity Goal (e.g. Acquisition + 45 days)

    // --- Market Intelligence (Variable Management) ---

    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_classification")
    private InventoryClassification classification; // PLATINUM, GOLD, SILVER, BRONZE

    @Column(name = "market_days_supply")
    private Integer marketDaysSupply; // MDS (e.g., 40 days)

    @Column(name = "market_average_price")
    private BigDecimal marketAveragePrice; // Context for pricing

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;

    // --- Integration ---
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
        PLATINUM, // High Demand, High Profit (Hold Price)
        GOLD, // Balanced
        SILVER, // Volume
        BRONZE, // Problematic (Exit fast)
        SCRAP // Wholesale/Auction
    }
}
