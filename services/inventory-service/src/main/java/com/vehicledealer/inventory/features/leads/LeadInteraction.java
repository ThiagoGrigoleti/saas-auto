package com.vehicledealer.inventory.features.leads;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.util.Map;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lead_interactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class LeadInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String remoteJid;
    @Enumerated(EnumType.STRING)
    private InteractionType type;

    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    private Double value; // Generic value: Seconds, Currency, etc.

    private Integer scoreImpact;

    @CreatedDate
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "lead_id")
    @lombok.ToString.Exclude
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Lead lead;

    public enum InteractionType {
        WHATSAPP_MESSAGE,
        SITE_VISIT,
        VDP_VISIT,
        EMAIL_OPENED,
        PHONE_CALL,
        SIMULATION,
        PHOTOS
    }
}
