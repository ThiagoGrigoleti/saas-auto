package com.vehicledealer.financial.features.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audits")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/simulation")
    public ResponseEntity<AuditCalculator.CalculationResult> simulate(
            @RequestParam UUID bankId,
            @RequestParam BigDecimal amount,
            @RequestParam Integer term,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(auditService.simulate(bankId, amount, term, date));
    }

    @PostMapping
    public ResponseEntity<FinancingAudit> createAudit(
            @RequestParam UUID bankId,
            @RequestParam UUID leadId,
            @RequestParam BigDecimal amount,
            @RequestParam Integer term,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(auditService.createAudit(bankId, leadId, amount, term, date));
    }

    @PostMapping("/{id}/reconcile")
    public ResponseEntity<FinancingAudit> reconcile(
            @PathVariable UUID id,
            @RequestParam BigDecimal receivedAmount) {
        return ResponseEntity.ok(auditService.reconcile(id, receivedAmount));
    }
}
