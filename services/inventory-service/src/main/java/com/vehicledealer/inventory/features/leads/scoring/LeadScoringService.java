package com.vehicledealer.inventory.features.leads.scoring;

import com.vehicledealer.inventory.features.leads.Lead;
import com.vehicledealer.inventory.features.leads.LeadInteraction;
import com.vehicledealer.inventory.features.leads.LeadInteraction.InteractionType;
import com.vehicledealer.inventory.features.leads.LeadInteractionRepository;
import com.vehicledealer.inventory.features.leads.LeadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeadScoringService {

    private final LeadInteractionRepository interactionRepository;
    private final LeadRepository leadRepository;

    private static final int CURRENT_VERSION = 1;

    private static final double BETA_0 = -5.0;
    private static final double BETA_VDP = 0.8;
    private static final double BETA_TIME_MIN = 0.1;
    private static final double BETA_WHATSAPP = 2.5;
    private static final double BETA_SIMULATION = 3.0;

    @Async
    @Transactional
    public void processInteraction(UUID leadId, InteractionType type, Double value, Map<String, Object> metadata) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found"));

        boolean ignored = shouldIgnoreInteraction(lead, type, metadata);
        int impact = ignored ? 0 : calculateUnitImpact(type);

        saveInteraction(lead, type, value, metadata, impact);

        recalculateLeadScore(lead);
    }

    private boolean shouldIgnoreInteraction(Lead lead, InteractionType type, Map<String, Object> metadata) {
        if (type == InteractionType.VDP_VISIT && metadata != null && metadata.containsKey("vin")) {
            String vin = (String) metadata.get("vin");
            LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

            List<LeadInteraction> recent = interactionRepository.findByLeadIdAndTypeAndCreatedAtAfter(
                    lead.getId(), type, oneHourAgo);

            return recent.stream().anyMatch(i -> i.getMetadata() != null && vin.equals(i.getMetadata().get("vin")));
        }
        return false;
    }

    private int calculateUnitImpact(InteractionType type) {
        return switch (type) {
            case VDP_VISIT -> 10;
            case WHATSAPP_MESSAGE -> 50;
            case SIMULATION -> 70;
            case PHOTOS -> 5;
            default -> 1;
        };
    }

    private void saveInteraction(Lead lead, InteractionType type, Double value, Map<String, Object> metadata,
            int scoreImpact) {
        LeadInteraction interaction = LeadInteraction.builder()
                .lead(lead)
                .remoteJid(lead.getRemoteJid())
                .type(type)
                .value(value)
                .metadata(metadata)
                .scoreImpact(scoreImpact)
                .createdAt(LocalDateTime.now())
                .build();
        interactionRepository.save(interaction);

        lead.setLastInteractionAt(LocalDateTime.now());
    }

    private void recalculateLeadScore(Lead lead) {
        LocalDateTime windowStart = LocalDateTime.now().minusDays(30);
        List<LeadInteraction> history = interactionRepository.findRecentInteractions(lead.getId(), windowStart);

        long vdpCount = history.stream()
                .filter(i -> i.getType() == InteractionType.VDP_VISIT)
                .map(i -> i.getMetadata() != null ? (String) i.getMetadata().get("vin") : "unknown-" + i.getId())
                .distinct()
                .count();

        boolean hasWhatsapp = history.stream().anyMatch(i -> i.getType() == InteractionType.WHATSAPP_MESSAGE);
        boolean hasSimulation = history.stream().anyMatch(i -> i.getType() == InteractionType.SIMULATION);

        double timeOnSiteMinutes = history.stream()
                .filter(i -> i.getType() == InteractionType.SITE_VISIT && i.getValue() != null)
                .mapToDouble(i -> i.getValue() / 60.0)
                .sum();

        double z = BETA_0
                + (BETA_VDP * vdpCount)
                + (BETA_TIME_MIN * timeOnSiteMinutes)
                + (hasWhatsapp ? BETA_WHATSAPP : 0.0)
                + (hasSimulation ? BETA_SIMULATION : 0.0);

        double probability = 1.0 / (1.0 + Math.exp(-z));
        int baseScore = (int) (probability * 100);

        int finalScore = applyTimeDecay(baseScore, lead.getLastInteractionAt());

        lead.setBehavioralScore(finalScore);
        lead.setScoringVersion(CURRENT_VERSION);
        updateQuadrant(lead);
        leadRepository.save(lead);
    }

    private int applyTimeDecay(int score, LocalDateTime lastInteraction) {
        if (lastInteraction == null)
            return score;
        long hoursDiff = ChronoUnit.HOURS.between(lastInteraction, LocalDateTime.now());
        return (int) (score * Math.exp(-0.01 * hoursDiff));
    }

    private void updateQuadrant(Lead lead) {
        int behavioral = lead.getBehavioralScore() != null ? lead.getBehavioralScore() : 0;
        int profile = lead.getProfileScore() != null ? lead.getProfileScore() : 50;

        if (behavioral >= 70 && profile >= 70) {
            lead.setMatrixQuadrant(Lead.MatrixQuadrant.Q1_HOT);
        } else if (behavioral < 50 && profile >= 70) {
            lead.setMatrixQuadrant(Lead.MatrixQuadrant.Q2_WARM);
        } else if (behavioral >= 70 && profile < 50) {
            lead.setMatrixQuadrant(Lead.MatrixQuadrant.Q3_MISALIGNED);
        } else {
            lead.setMatrixQuadrant(Lead.MatrixQuadrant.Q4_COLD);
        }
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldInteractions() {
        log.info("Running interaction cleanup job...");
        interactionRepository.deleteByCreatedAtBefore(LocalDateTime.now().minusDays(90));
        log.info("Interaction cleanup job finished.");
    }
}
