package com.vehicledealer.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleCreateDTO {

    @NotBlank(message = "Placa é obrigatória")
    private String plate;

    private String renavam;
    private String chassis;

    @NotBlank(message = "Marca é obrigatória")
    private String brand;

    @NotBlank(message = "Modelo é obrigatório")
    private String model;

    private String version;

    @NotNull(message = "Ano de fabricação é obrigatório")
    @Positive
    private Integer yearManufacture;

    @NotNull(message = "Ano do modelo é obrigatório")
    @Positive
    private Integer yearModel;

    private String color;
    private String fuelType;
    private Integer mileage;

    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private BigDecimal repairCosts;

    private List<String> options;
    private List<String> photos;
}
