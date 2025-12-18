package com.vehicledealer.inventory.features.vehicle;

import com.vehicledealer.inventory.features.vehicle.Vehicle.InventoryClassification;
import com.vehicledealer.inventory.features.vehicle.Vehicle.VehicleStatus;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
public class VehicleRequestDTO {
    @NotBlank(message = "Make is required")
    private String make;

    @NotBlank(message = "Model is required")
    private String model;

    private String version;

    @NotNull(message = "Manufacturing year is required")
    @Min(value = 1900, message = "Invalid year")
    private Integer manufacturingYear;

    @NotNull(message = "Model year is required")
    @Min(value = 1900, message = "Invalid year")
    private Integer modelYear;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must be positive")
    private BigDecimal price;

    @Min(value = 0, message = "Mileage cannot be negative")
    private Integer mileage;

    @NotBlank(message = "Color is required")
    private String color;

    @NotBlank(message = "Fuel type is required")
    private String fuelType;

    @NotBlank(message = "Transmission is required")
    private String transmission;

    @NotBlank(message = "Plate is required")
    private String plate;

    @NotBlank(message = "Chassis is required")
    private String chassis;

    // --- Financials ---
    @DecimalMin(value = "0.0", message = "Acquisition cost must be positive")
    private BigDecimal acquisitionCost;

    @DecimalMin(value = "0.0")
    private BigDecimal estimatedReconCost;

    @PastOrPresent
    private LocalDate acquisitionDate;

    // --- Strategy ---
    private InventoryClassification classification;
    private Integer marketDaysSupply;
    private BigDecimal marketAveragePrice;

    private VehicleStatus status;
    private Map<String, Object> integrationData;
}
