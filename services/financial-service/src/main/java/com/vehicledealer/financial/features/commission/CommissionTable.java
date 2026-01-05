package com.vehicledealer.financial.features.commission;

import com.vehicledealer.financial.features.bank.Bank;
import com.vehicledealer.financial.shared.TenantAwareEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commission_tables")
@Getter
@Setter
@Audited
public class CommissionTable extends TenantAwareEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_id", nullable = false)
    private Bank bank;

    @NotNull
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @NotNull
    @Column(name = "valid_to", nullable = false)
    private LocalDate validTo;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "description")
    private String description;

    @Column(name = "default_bank_fee", precision = 10, scale = 2)
    private java.math.BigDecimal defaultBankFee = java.math.BigDecimal.ZERO;

    @OneToMany(mappedBy = "commissionTable", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CommissionCoefficient> coefficients = new ArrayList<>();

    public void addCoefficient(CommissionCoefficient coefficient) {
        coefficients.add(coefficient);
        coefficient.setCommissionTable(this);
    }

    public void removeCoefficient(CommissionCoefficient coefficient) {
        coefficients.remove(coefficient);
        coefficient.setCommissionTable(null);
    }
}
