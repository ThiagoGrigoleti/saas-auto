package com.vehicledealer.inventory.service;

import com.vehicledealer.inventory.domain.Vehicle;
import com.vehicledealer.inventory.dto.VehicleCreateDTO;
import com.vehicledealer.inventory.dto.VehicleResponseDTO;
import com.vehicledealer.inventory.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    @Transactional
    public VehicleResponseDTO createVehicle(VehicleCreateDTO dto, UUID tenantId) {
        if (vehicleRepository.existsByPlateAndTenantId(dto.getPlate(), tenantId)) {
            throw new IllegalArgumentException("Veículo com placa " + dto.getPlate() + " já existe nesta loja.");
        }

        Vehicle vehicle = mapToEntity(dto, tenantId);
        calculateMargin(vehicle);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return mapToResponse(savedVehicle);
    }

    private void calculateMargin(Vehicle vehicle) {
        if (vehicle.getExpectedMargin() == null && vehicle.getSellingPrice() != null
                && vehicle.getPurchasePrice() != null) {
            BigDecimal repair = vehicle.getRepairCosts() != null ? vehicle.getRepairCosts() : BigDecimal.ZERO;
            vehicle.setExpectedMargin(vehicle.getSellingPrice().subtract(vehicle.getPurchasePrice()).subtract(repair));
        }
    }

    private Vehicle mapToEntity(VehicleCreateDTO dto, UUID tenantId) {
        return Vehicle.builder()
                .tenantId(tenantId)
                .plate(dto.getPlate())
                .renavam(dto.getRenavam())
                .chassis(dto.getChassis())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .version(dto.getVersion())
                .yearManufacture(dto.getYearManufacture())
                .yearModel(dto.getYearModel())
                .color(dto.getColor())
                .fuelType(dto.getFuelType())
                .mileage(dto.getMileage())
                .purchasePrice(dto.getPurchasePrice())
                .sellingPrice(dto.getSellingPrice())
                .repairCosts(dto.getRepairCosts())
                .options(dto.getOptions())
                .photos(dto.getPhotos())
                .build();
    }

    private VehicleResponseDTO mapToResponse(Vehicle vehicle) {
        return VehicleResponseDTO.builder()
                .id(vehicle.getId())
                .plate(vehicle.getPlate())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .version(vehicle.getVersion())
                .yearManufacture(vehicle.getYearManufacture())
                .yearModel(vehicle.getYearModel())
                .color(vehicle.getColor())
                .fuelType(vehicle.getFuelType())
                .mileage(vehicle.getMileage())
                .sellingPrice(vehicle.getSellingPrice())
                .status(vehicle.getStatus())
                .photos(vehicle.getPhotos())
                .options(vehicle.getOptions())
                .integrationData(vehicle.getIntegrationData())
                .createdAt(vehicle.getCreatedAt())
                .build();
    }
}
