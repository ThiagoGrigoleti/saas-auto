package com.vehicledealer.financial.features.audit;

import com.vehicledealer.financial.features.commission.CommissionCoefficient;
import com.vehicledealer.financial.features.commission.CommissionTable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Component
public class AuditCalculator {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.05");

    public CalculationResult calculate(BigDecimal financedAmount, Integer term, CommissionTable table) {

        BigDecimal coefficient = findCoefficient(table, term)
                .orElseThrow(() -> new IllegalArgumentException("No coefficient found for term: " + term));


        BigDecimal expected = financedAmount.multiply(coefficient)
                .setScale(2, RoundingMode.HALF_EVEN);

        return new CalculationResult(coefficient, expected);
    }

    public AuditStatus determineStatus(BigDecimal expected, BigDecimal received) {
        if (received == null || received.compareTo(BigDecimal.ZERO) == 0) {
            return AuditStatus.PENDING;
        }

        BigDecimal delta = expected.subtract(received);
        if (delta.abs().compareTo(TOLERANCE) > 0) {
            return AuditStatus.DIVERGENT;
        }
        return AuditStatus.CONCILIATED_OK;
    }

    private Optional<BigDecimal> findCoefficient(CommissionTable table, Integer term) {
        return table.getCoefficients().stream()
                .filter(c -> c.getTermMonths().equals(term))
                .map(CommissionCoefficient::getCoefficient)
                .findFirst();
    }

    public record CalculationResult(BigDecimal coefficient, BigDecimal expectedValue) {}
}
