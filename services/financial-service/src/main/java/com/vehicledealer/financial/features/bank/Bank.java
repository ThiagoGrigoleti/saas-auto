package com.vehicledealer.financial.features.bank;

import com.vehicledealer.financial.shared.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "banks")
@Getter
@Setter
@Audited
public class Bank extends AbstractEntity {

    @NotBlank
    @Column(name = "name", nullable = false)
    private String name;

    @NotBlank
    @Column(name = "febraban_code", nullable = false, unique = true)
    private String febrabanCode;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
