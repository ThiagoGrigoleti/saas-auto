package com.vehicledealer.inventory.features.integration.domain;

import com.vehicledealer.inventory.common.entity.TenantAware;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationStatus;
import com.vehicledealer.inventory.features.vehicle.Vehicle;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vehicle_integrations", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "vehicle_id", "portal" })
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleIntegration extends TenantAware {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private IntegrationPortal portal;

    @Column(name = "external_id")
    private String externalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private IntegrationStatus status;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "last_sync_at")
    private LocalDateTime lastSyncAt;

    public void markAsSynced(String externalId) {
        this.status = IntegrationStatus.SYNCED;
        this.externalId = externalId;
        this.lastSyncAt = LocalDateTime.now();
        this.errorMessage = null;
    }

    public void markAsError(String message) {
        this.status = IntegrationStatus.ERROR;
        this.errorMessage = message;
        this.lastSyncAt = LocalDateTime.now();
    }
}
