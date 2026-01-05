package com.vehicledealer.financial.features.simulation;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SimulationRequest {

    @NotNull
    @Positive
    private BigDecimal vehicleValue;

    @NotNull
    private BigDecimal downPayment;

    @NotEmpty
    private List<Integer> terms;
}
