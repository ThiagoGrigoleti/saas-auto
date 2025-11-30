package com.vehicledealer.inventory.controller;

import com.vehicledealer.inventory.dto.VehicleCreateDTO;
import com.vehicledealer.inventory.dto.VehicleResponseDTO;
import com.vehicledealer.inventory.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> create(
            @RequestHeader("X-Tenant-ID") String tenantIdStr,
            @RequestBody @Valid VehicleCreateDTO dto) {

        UUID tenantId;
        try {
            tenantId = UUID.fromString(tenantIdStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("X-Tenant-ID inválido");
        }

        VehicleResponseDTO response = vehicleService.createVehicle(dto, tenantId);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }
}
