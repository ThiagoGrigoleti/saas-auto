package com.vehicledealer.lead.features.lead;

import com.vehicledealer.lead.config.RabbitMQConfig;
import com.vehicledealer.lead.features.lead.dto.LeadRequestDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class LeadMessageListener {

    private final LeadService leadService;
    private final LeadRepository leadRepository;
    private final LeadScoringService leadScoringService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_LEAD)
    public void onLeadMessageReceived(LeadMessageReceivedEvent event) {
        log.info("Received lead event for remoteJid={}", event.remoteJid());

        String phone = event.remoteJid().replace("@s.whatsapp.net", "");
        String tenantId = "default";

        var existing = leadRepository.findByPhoneAndTenantId(phone, tenantId);
        if (existing.isPresent()) {
            Lead lead = existing.get();
            lead.setLastContactDate(LocalDateTime.now());
            String currentNotes = lead.getNotes() != null ? lead.getNotes() : "";
            lead.setNotes(currentNotes + "\n[" + LocalDateTime.now() + "] WhatsApp: " + event.content());
            leadRepository.save(lead);
            leadScoringService.scoreFromAiAnalysis(lead, event.metadata());
            log.info("Lead updated for phone={}", phone);
            return;
        }

        String firstName = event.pushName() != null ? event.pushName() : event.remoteJid();
        String vehicleInterest = event.metadata() != null
                ? (String) event.metadata().get("interestVehicle")
                : null;

        LeadRequestDTO request = new LeadRequestDTO(
                firstName,
                "",
                phone + "@whatsapp",
                phone,
                null,
                null,
                Lead.LeadSource.WHATSAPP,
                event.content(),
                vehicleInterest,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        leadService.createLead(request, tenantId);

        leadRepository.findByPhoneAndTenantId(phone, tenantId)
                .ifPresent(lead -> leadScoringService.scoreFromAiAnalysis(lead, event.metadata()));

        log.info("Lead created from WhatsApp message for phone={}", phone);
    }
}
