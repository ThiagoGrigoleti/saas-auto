package com.vehicledealer.financial.features.audit;

import com.vehicledealer.financial.features.commission.CommissionService;
import com.vehicledealer.financial.features.commission.CommissionTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final FinancingAuditRepository auditRepository;
    private final CommissionService commissionService;
    private final AuditCalculator auditCalculator;

    @Transactional(readOnly = true)
    public AuditCalculator.CalculationResult simulate(UUID bankId, BigDecimal amount, Integer term, LocalDate date) {
        CommissionTable table = commissionService.findTableForDate(bankId, date);
        return auditCalculator.calculate(amount, term, table);
    }

    @Transactional
    public FinancingAudit createAudit(UUID bankId, UUID leadId, BigDecimal amount, Integer term, LocalDate date) {
        CommissionTable table = commissionService.findTableForDate(bankId, date);
        AuditCalculator.CalculationResult result = auditCalculator.calculate(amount, term, table);

        FinancingAudit audit = new FinancingAudit();
        audit.setLeadId(leadId);
        audit.setSaleDate(date);
        audit.setFinancedAmount(amount);
        audit.setTerms(term);
        audit.setAppliedTable(table);
        audit.setAppliedCoefficient(result.coefficient());
        audit.setExpectedCommission(result.expectedValue());
        

        audit.setStatus(AuditStatus.PENDING);
        
        return auditRepository.save(audit);
    }

    @Transactional
    public FinancingAudit reconcile(UUID auditId, BigDecimal receivedAmount) {
        FinancingAudit audit = auditRepository.findById(auditId)
                .orElseThrow(() -> new IllegalArgumentException("Audit not found"));

        audit.setReceivedCommission(receivedAmount);
        audit.setDelta(audit.getExpectedCommission().subtract(receivedAmount));
        
        AuditStatus newStatus = auditCalculator.determineStatus(audit.getExpectedCommission(), receivedAmount);
        audit.setStatus(newStatus);

        return auditRepository.save(audit);
    }
}
