package com.vehicledealer.inventory.features.vehicle;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.history.Revision;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vehicledealer.inventory.audit.CustomRevisionEntity;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final VehicleExportService vehicleExportService;
    private final VehicleRepository vehicleRepository;

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> createVehicle(@Valid @RequestBody VehicleRequestDTO dto) {
        return new ResponseEntity<>(vehicleService.createVehicle(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<org.springframework.data.domain.Page<VehicleResponseDTO>> getAllVehicles(
            @org.springframework.web.bind.annotation.ModelAttribute VehicleFilterDTO filter,
            @org.springframework.data.web.PageableDefault(size = 20) org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(vehicleService.getAllVehicles(filter, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> getVehicleById(@PathVariable UUID id) {
        return ResponseEntity.ok(vehicleService.getVehicleById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> updateVehicle(@PathVariable UUID id,
            @Valid @RequestBody VehicleRequestDTO dto) {
        return ResponseEntity.ok(vehicleService.updateVehicle(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable UUID id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/csv")
    public void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=utf-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"estoque.csv\"");
        vehicleExportService.exportToCsv(response.getWriter());
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<VehicleResponseDTO> reserveVehicle(@PathVariable UUID id) {
        return ResponseEntity.ok(vehicleService.reserveVehicle(id));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<VehicleRevisionDTO>> getVehicleHistory(@PathVariable UUID id) {
        List<VehicleRevisionDTO> history = vehicleRepository.findRevisions(id).stream()
                .map(revision -> {
                    Object delegate = revision.getMetadata().getDelegate();
                    String userId = null;
                    String tenantId = null;
                    if (delegate instanceof CustomRevisionEntity custom) {
                        userId = custom.getUserId();
                        tenantId = custom.getTenantId();
                    }
                    return VehicleRevisionDTO.from(revision, userId, tenantId);
                })
                .toList();

        return ResponseEntity.ok(history);
    }
}
