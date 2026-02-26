package com.vehicledealer.lead.features.lead;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeadScoringService {

    private final LeadRepository leadRepository;

    @Transactional
    public void scoreFromAiAnalysis(Lead lead, Map<String, Object> metadata) {
        if (metadata == null) {
            return;
        }

        String purchaseIntent = (String) metadata.get("purchaseIntent");
        String budget = (String) metadata.get("budget");
        String urgency = (String) metadata.get("urgency");

        int score = lead.getScore() != null ? lead.getScore() : 0;
        Lead.LeadTemperature temperature = Lead.LeadTemperature.COLD;

        if ("ALTA".equalsIgnoreCase(purchaseIntent)) {
            score += 40;
            temperature = budget != null && !budget.isBlank()
                    ? Lead.LeadTemperature.HOT
                    : Lead.LeadTemperature.WARM;
        } else if ("MEDIA".equalsIgnoreCase(purchaseIntent)) {
            score += 20;
            temperature = Lead.LeadTemperature.WARM;
        } else {
            score += 5;
        }

        if ("HIGH".equalsIgnoreCase(urgency)) {
            score += 15;
        } else if ("MEDIUM".equalsIgnoreCase(urgency)) {
            score += 5;
        }

        lead.setScore(score);
        lead.setTemperature(temperature);

        Lead.LeadQualification qualification = resolveQualification(score);
        lead.setQualification(qualification);

        leadRepository.save(lead);
        log.info("Lead {} scored: score={}, temperature={}, qualification={}", lead.getId(), score, temperature, qualification);
    }

    private Lead.LeadQualification resolveQualification(int score) {
        if (score >= 60) return Lead.LeadQualification.HIGHLY_QUALIFIED;
        if (score >= 40) return Lead.LeadQualification.QUALIFIED;
        if (score >= 20) return Lead.LeadQualification.WORKING;
        return Lead.LeadQualification.UNQUALIFIED;
    }
}
