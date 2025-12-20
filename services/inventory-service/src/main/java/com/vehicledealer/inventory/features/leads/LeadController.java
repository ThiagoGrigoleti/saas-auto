package com.vehicledealer.inventory.features.leads;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping
    public ResponseEntity<LeadResponseDTO> createLead(@Valid @RequestBody LeadRequestDTO dto) {
        return new ResponseEntity<>(leadService.createLead(dto), HttpStatus.CREATED);
    }

    @PostMapping("/interactions")
    public ResponseEntity<Void> registerInteraction(@Valid @RequestBody InteractionRequestDTO dto) {
        leadService.registerInteraction(dto);
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public ResponseEntity<List<LeadResponseDTO>> getAllLeads() {
        return ResponseEntity.ok(leadService.getAllLeads());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeadResponseDTO> getLeadById(@PathVariable UUID id) {
        return ResponseEntity.ok(leadService.getLeadById(id));
    }
}
