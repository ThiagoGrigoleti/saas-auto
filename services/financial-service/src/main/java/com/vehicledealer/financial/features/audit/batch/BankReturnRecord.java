package com.vehicledealer.financial.features.audit.batch;

import java.math.BigDecimal;

public record BankReturnRecord(String contratoId, BigDecimal valorPago) {}
