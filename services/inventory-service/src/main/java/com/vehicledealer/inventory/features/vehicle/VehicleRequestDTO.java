package com.vehicledealer.inventory.features.vehicle;

import com.vehicledealer.inventory.features.vehicle.Vehicle.InventoryClassification;
import com.vehicledealer.inventory.features.vehicle.Vehicle.VehicleStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequestDTO {

    @NotBlank(message = "Make is required")
    @Size(min = 2, max = 50, message = "Make must be between 2 and 50 characters")
    private String make;

    @NotBlank(message = "Model is required")
    @Size(min = 1, max = 50, message = "Model must be between 1 and 50 characters")
    private String model;

    @Size(max = 50, message = "Version must be at most 50 characters")
    private String version;

    @NotNull(message = "Manufacturing year is required")
    @Min(value = 1900, message = "Invalid manufacturing year")
    @Max(value = 2100, message = "Invalid manufacturing year")
    private Integer manufacturingYear;

    @NotNull(message = "Model year is required")
    @Min(value = 1900, message = "Invalid model year")
    @Max(value = 2100, message = "Invalid model year")
    private Integer modelYear;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    private BigDecimal price;

    @NotNull(message = "Mileage is required")
    @Min(value = 0, message = "Mileage cannot be negative")
    private Integer mileage;

    @NotBlank(message = "Color is required")
    private String color;

    @NotBlank(message = "Fuel type is required")
    private String fuelType;

    @NotBlank(message = "Transmission is required")
    private String transmission;

    @NotBlank(message = "Plate is required")
    @Pattern(regexp = "[A-Z]{3}[0-9][0-9A-Z][0-9]{2}", message = "Invalid license plate format (Mercosul or Standard)")
    private String plate;

    @NotBlank(message = "Chassis is required")
    @Size(min = 17, max = 17, message = "Chassis must be exactly 17 characters")
    private String chassis;

    // --- Financials ---
    @DecimalMin(value = "0.0", message = "Acquisition cost must be positive")
    private BigDecimal acquisitionCost;

    @DecimalMin(value = "0.0", message = "Estimated recon cost must be positive")
    private BigDecimal estimatedReconCost;

    @PastOrPresent(message = "Acquisition date cannot be in the future")
    private LocalDate acquisitionDate;

    // --- Strategy ---
    private InventoryClassification classification;

    @Min(value = 0, message = "Market days supply must be positive")
    private Integer marketDaysSupply;

    @DecimalMin(value = "0.0", message = "Market average price must be positive")
    private BigDecimal marketAveragePrice;

    private VehicleStatus status;
    private Map<String, Object> integrationData;

    @AssertTrue(message = "Model year must be greater than or equal to manufacturing year")
    public boolean isValidModelYear() {
        if (manufacturingYear == null || modelYear == null) {
            return true;
        }
        return modelYear >= manufacturingYear;
    }
}
