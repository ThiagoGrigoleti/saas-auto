package com.vehicledealer.financial.features.simulation;

import com.vehicledealer.financial.features.commission.CommissionCoefficient;
import com.vehicledealer.financial.features.commission.CommissionRepository;
import com.vehicledealer.financial.features.commission.CommissionTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SimulationService {

    private final CommissionRepository commissionRepository;

    public List<SimulationResult> simulate(SimulationRequest request, String tenantId) {
        log.info("Starting simulation for tenant: {}", tenantId);


        List<CommissionTable> activeTables = commissionRepository.findAllActiveByTenant(tenantId);
        if (activeTables.isEmpty()) {
            return List.of();
        }


        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<List<SimulationResult>>> futures = activeTables.stream()
                    .map(table -> CompletableFuture.supplyAsync(() -> calculateScenario(table, request), executor))
                    .toList();

            List<SimulationResult> allResults = futures.stream()
                    .map(CompletableFuture::join)
                    .flatMap(List::stream)
                    .filter(this::isValidResult) // Zero Filter
                    .collect(Collectors.toList());

            applyRanking(allResults);

            return allResults;
        }
    }

    private List<SimulationResult> calculateScenario(CommissionTable table, SimulationRequest request) {
        List<SimulationResult> results = new ArrayList<>();
        BigDecimal netValue = request.getVehicleValue().subtract(request.getDownPayment());
        
        BigDecimal baseForInstallment = netValue.add(table.getDefaultBankFee() != null ? table.getDefaultBankFee() : BigDecimal.ZERO);
        
        BigDecimal baseForCommission = netValue; 

        for (Integer term : request.getTerms()) {
            table.getCoefficients().stream()
                    .filter(c -> c.getTermMonths().equals(term))
                    .findFirst()
                    .findFirst()
                    .ifPresent(coef -> {
                        BigDecimal installment = baseForInstallment.multiply(coef.getClientFactor() != null ? coef.getClientFactor() : BigDecimal.ZERO)
                                .setScale(2, RoundingMode.HALF_EVEN);

                        BigDecimal commission = baseForCommission.multiply(coef.getCoefficient())
                                .setScale(2, RoundingMode.HALF_EVEN);

                        results.add(SimulationResult.builder()
                                .bankName(table.getBank().getName())
                                .tableName(table.getDescription())
                                .term(term)
                                .monthlyInstallment(installment)
                                .totalCommission(commission)
                                .isBestProfit(false)
                                .isBestInstallment(false)
                                .build());
                    });
        }
        return results;
    }

    private void applyRanking(List<SimulationResult> results) {
        if (results.isEmpty()) return;


        BigDecimal maxProfit = results.stream()
                .map(SimulationResult::getTotalCommission)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);


        BigDecimal minInstallment = results.stream()
                .filter(r -> r.getMonthlyInstallment().compareTo(BigDecimal.ZERO) > 0)
                .map(SimulationResult::getMonthlyInstallment)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        results.forEach(r -> {
            if (r.getTotalCommission().compareTo(maxProfit) == 0) {
                r.setBestProfit(true);
            }
            if (r.getMonthlyInstallment().compareTo(minInstallment) == 0 && minInstallment.compareTo(BigDecimal.ZERO) > 0) {
                r.setBestInstallment(true);
            }
        });
        

        results.sort(Comparator.comparing(SimulationResult::getTotalCommission).reversed()
                .thenComparing(SimulationResult::getMonthlyInstallment));
    }

    private boolean isValidResult(SimulationResult result) {
        boolean valid = result.getMonthlyInstallment().compareTo(new BigDecimal("0.01")) > 0 
                && result.getTotalCommission().compareTo(BigDecimal.ZERO) > 0;
        
        if (!valid) {
            log.warn("Dropped Invalid Simulation Result (Zero/Negative) - Bank: {}, Term: {}, Installment: {}", 
                    result.getBankName(), result.getTerm(), result.getMonthlyInstallment());
        }
        return valid;
    }
}
