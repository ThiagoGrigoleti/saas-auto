package com.vehicledealer.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponseDTO {
    private UUID id;
    private String plate;
    private String brand;
    private String model;
    private String version;
    private Integer yearManufacture;
    private Integer yearModel;
    private String color;
    private String fuelType;
    private Integer mileage;
    private BigDecimal sellingPrice;
    private String status;
    private List<String> photos;
    private List<String> options;
    private Map<String, String> integrationData;
    private LocalDateTime createdAt;
}
