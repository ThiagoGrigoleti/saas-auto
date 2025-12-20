package com.vehicledealer.inventory.features.vehicle;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleResponseDTO createVehicle(VehicleRequestDTO dto) {
        if (vehicleRepository.existsByPlate(dto.getPlate())) {
            throw new IllegalArgumentException("Vehicle with this plate already exists");
        }
        if (vehicleRepository.existsByChassis(dto.getChassis())) {
            throw new IllegalArgumentException("Vehicle with this chassis already exists");
        }

        Vehicle vehicle = mapToEntity(dto);
        vehicle.setStatus(Vehicle.VehicleStatus.AVAILABLE);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return mapToDTO(savedVehicle);
    }

    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> getAllVehicles() {
        return vehicleRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VehicleResponseDTO getVehicleById(UUID id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found")); // Usando IllegalArgument para
                                                                                       // simplicidade com o novo
                                                                                       // handler
        return mapToDTO(vehicle);
    }

    public VehicleResponseDTO updateVehicle(UUID id, VehicleRequestDTO dto) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        vehicle.setMake(dto.getMake());
        vehicle.setModel(dto.getModel());
        vehicle.setVersion(dto.getVersion());
        vehicle.setPrice(dto.getPrice());
        vehicle.setMileage(dto.getMileage());
        vehicle.setColor(dto.getColor());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setTransmission(dto.getTransmission());

        if (dto.getStatus() != null) {
            vehicle.setStatus(dto.getStatus());
        }
        if (dto.getAcquisitionCost() != null)
            vehicle.setAcquisitionCost(dto.getAcquisitionCost());
        if (dto.getEstimatedReconCost() != null)
            vehicle.setEstimatedReconCost(dto.getEstimatedReconCost());
        if (dto.getClassification() != null)
            vehicle.setClassification(dto.getClassification());
        if (dto.getMarketDaysSupply() != null)
            vehicle.setMarketDaysSupply(dto.getMarketDaysSupply());

        if (dto.getIntegrationData() != null) {
            vehicle.setIntegrationData(dto.getIntegrationData());
        }

        return mapToDTO(vehicleRepository.save(vehicle));
    }

    public void deleteVehicle(UUID id) {
        if (!vehicleRepository.existsById(id)) {
            throw new IllegalArgumentException("Vehicle not found");
        }
        vehicleRepository.deleteById(id);
    }

    private Vehicle mapToEntity(VehicleRequestDTO dto) {
        // Lógica simples: se a data de aquisição faltar, assume hoje
        LocalDate acqDate = dto.getAcquisitionDate() != null ? dto.getAcquisitionDate() : LocalDate.now();

        return Vehicle.builder()
                .make(dto.getMake())
                .model(dto.getModel())
                .version(dto.getVersion())
                .manufacturingYear(dto.getManufacturingYear())
                .modelYear(dto.getModelYear())
                .price(dto.getPrice())
                .mileage(dto.getMileage())
                .color(dto.getColor())
                .fuelType(dto.getFuelType())
                .transmission(dto.getTransmission())
                .plate(dto.getPlate())
                .chassis(dto.getChassis())
                // Financeiro
                .acquisitionCost(dto.getAcquisitionCost())
                .estimatedReconCost(dto.getEstimatedReconCost())
                .acquisitionDate(acqDate)
                .targetSaleDate(acqDate.plusDays(45)) // Meta de Velocidade: Giro de 45 dias
                // Estratégia
                .classification(dto.getClassification())
                .marketDaysSupply(dto.getMarketDaysSupply())
                .marketAveragePrice(dto.getMarketAveragePrice())
                // Metadados
                .integrationData(dto.getIntegrationData())
                .build();
    }

    private VehicleResponseDTO mapToDTO(Vehicle vehicle) {
        return VehicleResponseDTO.builder()
                .id(vehicle.getId())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .version(vehicle.getVersion())
                .manufacturingYear(vehicle.getManufacturingYear())
                .modelYear(vehicle.getModelYear())
                .price(vehicle.getPrice())
                .mileage(vehicle.getMileage())
                .color(vehicle.getColor())
                .fuelType(vehicle.getFuelType())
                .transmission(vehicle.getTransmission())
                .plate(vehicle.getPlate())
                .chassis(vehicle.getChassis())
                // Financeiro
                .acquisitionCost(vehicle.getAcquisitionCost())
                .estimatedReconCost(vehicle.getEstimatedReconCost())
                .realReconCost(vehicle.getRealReconCost())
                .acquisitionDate(vehicle.getAcquisitionDate())
                .targetSaleDate(vehicle.getTargetSaleDate())
                // Estratégia
                .classification(vehicle.getClassification())
                .marketDaysSupply(vehicle.getMarketDaysSupply())
                .marketAveragePrice(vehicle.getMarketAveragePrice())
                // Metadados
                .status(vehicle.getStatus())
                .integrationData(vehicle.getIntegrationData())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }
}
