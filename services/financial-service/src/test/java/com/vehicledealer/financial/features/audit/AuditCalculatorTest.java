package com.vehicledealer.financial.features.audit;

import com.vehicledealer.financial.features.commission.CommissionCoefficient;
import com.vehicledealer.financial.features.commission.CommissionTable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AuditCalculatorTest {

    private final AuditCalculator calculator = new AuditCalculator();

    @Test
    void calculate_ShouldUseHalfEvenRounding_WhenFractionIsExactHalf() {
        // Table with 3.5% coefficient (0.035)
        CommissionTable table = createMockTable(48, new BigDecimal("0.035000"));

        // Value: 100.50 * 0.035 = 3.5175
        // HALF_EVEN rule: 
        // 3.515 -> 3.52 (Round to nearest even? No, 5 is nearest neighbor. 1 is odd, so round up to 2? Wait.)
        // RoundingMode.HALF_EVEN: "Round towards the nearest neighbor unless both neighbors are equidistant, in which case, round towards the even neighbor."
        // 3.5175. Standard 2 decimal places. 7 is the neighbor. 7 > 5. So it becomes 3.52.
        
        // Let's try something that actually hits the banker's rounding edge case.
        // We want result to end in .xx5
        // Example: 0.025 * 10 = 0.25. Round to 1 decimal place: 0.2 (2 is even).
        // Example: 0.035 * 10 = 0.35. Round to 1 decimal place: 0.4 (4 is even).
        
        // Real banking scenario: Coefficient 3.5% (0.035). 
        // Amount: 1,015.00 * 0.035 = 35.525
        // Round to 2 decimals using HALF_EVEN:
        // Neighbor is 2 (even). So we round down (keep as 2). Result should be 35.52.
        // If we used HALF_UP, it would be 35.53.
        
        BigDecimal amount = new BigDecimal("1015.00");
        AuditCalculator.CalculationResult result = calculator.calculate(amount, 48, table);

        assertEquals(new BigDecimal("35.52"), result.expectedValue());
    }

    @Test
    void calculate_ShouldSupportMassiveValues_WithoutOverflow() {
        // 10 Million financed
        BigDecimal amount = new BigDecimal("10000000.00");
        // Coefficient 1.333333%
        CommissionTable table = createMockTable(60, new BigDecimal("0.013333")); // 0.013333

        // Expected: 10,000,000 * 0.013333 = 133,330.00
        AuditCalculator.CalculationResult result = calculator.calculate(amount, 60, table);

        assertEquals(new BigDecimal("133330.00"), result.expectedValue());
    }
    
    @Test
    void determineStatus_ShouldAllowTolerance() {
        // Expected 100.00, Received 99.96 (Delta 0.04). Tolerance is 0.05. Status: OK.
        AuditStatus status = calculator.determineStatus(new BigDecimal("100.00"), new BigDecimal("99.96"));
        assertEquals(AuditStatus.CONCILIATED_OK, status);
        
        // Expected 100.00, Received 99.94 (Delta 0.06). > 0.05. Status: DIVERGENT.
        AuditStatus statusDiv = calculator.determineStatus(new BigDecimal("100.00"), new BigDecimal("99.94"));
        assertEquals(AuditStatus.DIVERGENT, statusDiv);
    }

    private CommissionTable createMockTable(int term, BigDecimal coeffValue) {
        CommissionTable table = new CommissionTable();
        CommissionCoefficient coeff = new CommissionCoefficient();
        coeff.setTermMonths(term);
        coeff.setCoefficient(coeffValue);
        table.setCoefficients(List.of(coeff));
        return table;
    }
}
