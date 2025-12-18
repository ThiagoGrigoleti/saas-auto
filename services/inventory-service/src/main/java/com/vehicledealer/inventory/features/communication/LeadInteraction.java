package com.vehicledealer.inventory.features.communication;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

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
    private String remoteJid; // Client's WhatsApp ID

    @Column(columnDefinition = "TEXT")
    private String rawMessage; // Transcribed text or original text

    @Enumerated(EnumType.STRING)
    private MessageType type; // TEXT, AUDIO

    // --- Intelligence Data ---
    private String interestVehicle;
    private String tradeInVehicle;
    private String downPayment;
    private String urgency; // HIGH, MEDIUM, LOW

    @CreatedDate
    private LocalDateTime createdAt;

    public enum MessageType {
        TEXT, AUDIO
    }
}
