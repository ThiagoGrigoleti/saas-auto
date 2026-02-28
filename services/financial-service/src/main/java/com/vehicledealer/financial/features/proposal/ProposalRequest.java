package com.vehicledealer.financial.features.proposal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProposalRequest {

    @NotBlank
    private String storeName;

    @NotBlank
    private String customerName;

    @NotBlank
    private String customerDocument;

    @NotBlank
    private String customerPhone;

    @NotBlank
    private String vehicleMake;

    @NotBlank
    private String vehicleModel;

    @NotBlank
    private String vehicleYear;

    @NotNull
    private BigDecimal vehiclePrice;

    @NotNull
    private BigDecimal downPayment;

    @NotNull
    private Integer installments;

    @NotNull
    private BigDecimal interestRate;

    @NotNull
    private BigDecimal monthlyInstallment;
}
