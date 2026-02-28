package com.vehicledealer.financial.features.audit;

import com.vehicledealer.financial.features.commission.CommissionTable;
import com.vehicledealer.financial.shared.TenantAwareEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "financing_audits")
@Getter
@Setter
@Audited
public class FinancingAudit extends TenantAwareEntity {

    @Column(name = "lead_id")
    private UUID leadId;

    @NotNull
    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;


    @NotNull
    @Column(name = "fin_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal financedAmount;

    @NotNull
    @Column(name = "fin_term", nullable = false)
    private Integer terms;

    @Column(name = "contract_reference")
    private String contractReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commission_table_id")
    private CommissionTable appliedTable;

    @Column(name = "applied_coefficient", precision = 10, scale = 6)
    private BigDecimal appliedCoefficient;


    @NotNull
    @Column(name = "expected_commission", nullable = false, precision = 19, scale = 2)
    private BigDecimal expectedCommission;

    @Column(name = "received_commission", precision = 19, scale = 2)
    private BigDecimal receivedCommission;

    @Column(name = "delta_amount", precision = 19, scale = 2)
    private BigDecimal delta;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AuditStatus status = AuditStatus.PENDING;
}
