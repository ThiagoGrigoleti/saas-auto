package com.vehicledealer.inventory.features.integration.repository;

import com.vehicledealer.inventory.features.integration.domain.VehicleIntegration;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleIntegrationRepository extends JpaRepository<VehicleIntegration, UUID> {

    // Busca para saber se já integramos esse veículo neste portal
    Optional<VehicleIntegration> findByVehicleIdAndPortal(UUID vehicleId, IntegrationPortal portal);

}
