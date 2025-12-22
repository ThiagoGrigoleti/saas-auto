package com.vehicledealer.financial.features.commission;

import com.vehicledealer.financial.shared.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.math.BigDecimal;

@Entity
@Table(name = "commission_coefficients")
@Getter
@Setter
@Audited
public class CommissionCoefficient extends AbstractEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commission_table_id", nullable = false)
    private CommissionTable commissionTable;

    @NotNull
    @Column(name = "term_months", nullable = false)
    private Integer termMonths;

    /**
     * Stored as 0.035000 for 3.5%
     * Precision: 10, Scale: 6
     */
    @NotNull
    @Column(name = "coefficient", nullable = false, precision = 10, scale = 6)
    private BigDecimal coefficient;

    /**
     * Stored as 0.01567800
     * Precision: 10, Scale: 8
     */
    @Column(name = "client_factor", precision = 10, scale = 8)
    private BigDecimal clientFactor = BigDecimal.ZERO;
}
