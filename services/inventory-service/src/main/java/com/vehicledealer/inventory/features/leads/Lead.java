package com.vehicledealer.inventory.features.leads;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.vehicledealer.inventory.common.entity.TenantAware;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "leads")
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
public class Lead extends TenantAware {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private String phone;
    private String email;
    @Enumerated(EnumType.STRING)
    private LeadStatus status;
    @Enumerated(EnumType.STRING)
    private LeadTemperature leadTemperature;
    private Integer leadScore;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
    @Column(unique = true, nullable = false)
    private String remoteJid;
    private String leadSource;
    private String leadType;
    @OneToMany(mappedBy = "lead", cascade = CascadeType.ALL, orphanRemoval = true)
    @lombok.ToString.Exclude
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<LeadInteraction> interactions;

    @Column(name = "behavioral_score")
    private Integer behavioralScore;

    @Column(name = "profile_score")
    private Integer profileScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "matrix_quadrant")
    private MatrixQuadrant matrixQuadrant;

    @Column(name = "last_interaction_at")
    private LocalDateTime lastInteractionAt;

    @Column(name = "scoring_version")
    private Integer scoringVersion;

    public enum MatrixQuadrant {
        Q1_HOT,
        Q2_WARM,
        Q3_MISALIGNED,
        Q4_COLD
    }

    public enum LeadStatus {
        NEW, CONTACTED, QUALIFIED, VISITING, NEGOTIATING, CONVERTED, LOST
    }

    public enum LeadTemperature {
        COLD, WARM, HOT
    }
}
