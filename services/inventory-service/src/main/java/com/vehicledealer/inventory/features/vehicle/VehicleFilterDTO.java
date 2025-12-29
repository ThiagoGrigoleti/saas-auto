package com.vehicledealer.inventory.features.vehicle;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class VehicleFilterDTO {
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Vehicle.VehicleStatus status;
    private Vehicle.InventoryClassification classification;
}
