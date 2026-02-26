package com.vehicledealer.lead.features.integration;

import com.vehicledealer.lead.features.integration.dto.VehicleSimpleDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(name = "inventory-service", url = "${clients.inventory.url}")
public interface InventoryClient {

    @GetMapping("/api/vehicles/{id}")
    VehicleSimpleDTO getVehicleById(@PathVariable("id") UUID id);
}
