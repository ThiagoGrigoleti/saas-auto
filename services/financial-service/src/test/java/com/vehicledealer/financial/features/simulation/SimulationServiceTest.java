package com.vehicledealer.financial.features.simulation;

import com.vehicledealer.financial.features.bank.Bank;
import com.vehicledealer.financial.features.commission.CommissionCoefficient;
import com.vehicledealer.financial.features.commission.CommissionRepository;
import com.vehicledealer.financial.features.commission.CommissionTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SimulationServiceTest {

    @Mock
    private CommissionRepository commissionRepository;

    @InjectMocks
    private SimulationService simulationService;

    private CommissionTable tableA;

    @BeforeEach
    void setup() {
        Bank bank = new Bank();
        bank.setName("Bank A");

        tableA = new CommissionTable();
        tableA.setBank(bank);
        tableA.setDescription("Table Standard");
        tableA.setDefaultBankFee(new BigDecimal("1000.00")); // TAC = 1000
        tableA.setActive(true);
        tableA.setValidFrom(LocalDate.now().minusDays(1));
        tableA.setValidTo(LocalDate.now().plusDays(10));

        CommissionCoefficient coef = new CommissionCoefficient();
        coef.setTermMonths(48);
        coef.setClientFactor(new BigDecimal("0.02000000")); // 2% PMT factor
        coef.setCoefficient(new BigDecimal("0.030000")); // 3% Commission
        tableA.addCoefficient(coef);
    }

    @Test
    @DisplayName("Should calculate Installment with TAC and Commission without TAC")
    void shouldCalculateCorrectlyWithTac() {
        // Given
        SimulationRequest request = new SimulationRequest();
        request.setVehicleValue(new BigDecimal("100000.00"));
        request.setDownPayment(new BigDecimal("20000.00"));
        request.setTerms(List.of(48));

        when(commissionRepository.findAllActiveByTenant(anyString())).thenReturn(List.of(tableA));

        // When
        List<SimulationResult> results = simulationService.simulate(request, "tenant-1");

        // Then
        assertFalse(results.isEmpty());
        SimulationResult result = results.get(0);

        // Net Value = 80,000
        // Base Installment = 80,000 + 1,000 (TAC) = 81,000
        // Installment = 81,000 * 0.02 = 1,620.00
        assertEquals(0, new BigDecimal("1620.00").compareTo(result.getMonthlyInstallment()));

        // Base Commission = 80,000 (Net)
        // Commission = 80,000 * 0.03 = 2,400.00
        assertEquals(0, new BigDecimal("2400.00").compareTo(result.getTotalCommission()));
    }
}
