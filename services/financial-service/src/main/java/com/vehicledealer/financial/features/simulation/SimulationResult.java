package com.vehicledealer.financial.features.simulation;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class SimulationResult {

    private String bankName;
    private String tableName;
    private Integer term;
    private BigDecimal monthlyInstallment;
    private BigDecimal totalCommission;
    
    private boolean isBestProfit;
    private boolean isBestInstallment;
}
