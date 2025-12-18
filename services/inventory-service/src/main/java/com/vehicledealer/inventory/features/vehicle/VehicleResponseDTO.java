package com.vehicledealer.inventory.features.vehicle;

import com.vehicledealer.inventory.features.vehicle.Vehicle.InventoryClassification;
import com.vehicledealer.inventory.features.vehicle.Vehicle.VehicleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponseDTO {
    private UUID id;
    private String make;
    private String model;
    private String version;
    private Integer manufacturingYear;
    private Integer modelYear;
    private Integer mileage;
    private String color;
    private String fuelType;
    private String transmission;
    private String plate;
    private String chassis;

    // Financials
    private BigDecimal price;
    private BigDecimal acquisitionCost;
    private BigDecimal estimatedReconCost;
    private BigDecimal realReconCost;
    private LocalDate acquisitionDate;
    private LocalDate targetSaleDate;

    // Strategy
    private InventoryClassification classification;
    private Integer marketDaysSupply;
    private BigDecimal marketAveragePrice;

    private VehicleStatus status;
    private Map<String, Object> integrationData;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
