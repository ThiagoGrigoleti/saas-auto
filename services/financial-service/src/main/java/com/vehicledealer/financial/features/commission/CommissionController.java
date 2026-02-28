package com.vehicledealer.financial.features.commission;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/commissions")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionService commissionService;

    @GetMapping("/banks/{bankId}")
    public ResponseEntity<CommissionTable> getActiveTable(
            @PathVariable UUID bankId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(commissionService.findTableForDate(bankId, date));
    }

    @PostMapping("/banks/{bankId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<CommissionTable> createTable(
            @PathVariable UUID bankId,
            @RequestBody @Valid CommissionTable table) {
        return ResponseEntity.ok(commissionService.createTable(bankId, table));
    }
}
