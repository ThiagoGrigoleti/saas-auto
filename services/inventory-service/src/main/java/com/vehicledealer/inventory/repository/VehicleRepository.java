package com.vehicledealer.inventory.repository;

import com.vehicledealer.inventory.domain.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {
    boolean existsByPlateAndTenantId(String plate, UUID tenantId);
}
