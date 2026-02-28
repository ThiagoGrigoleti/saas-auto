package com.vehicledealer.lead.features.integration.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record VehicleSimpleDTO(UUID id, String make, String model, BigDecimal price) {
}
