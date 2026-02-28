package com.vehicledealer.financial.features.audit.batch;

import java.math.BigDecimal;

public record BankReturnRecord(
        String contratoId,
        BigDecimal valorFinanciado,
        Integer prazo,
        BigDecimal comissaoEsperada,
        BigDecimal valorPago
) {}
