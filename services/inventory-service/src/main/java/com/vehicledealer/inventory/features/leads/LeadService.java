package com.vehicledealer.inventory.features.leads;

import com.vehicledealer.inventory.features.communication.intelligence.LeadScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final LeadScoringService leadScoringService;

    @Transactional
    public LeadResponseDTO createLead(LeadRequestDTO dto) {
        if (leadRepository.findByRemoteJid(dto.getRemoteJid()).isPresent()) {
            throw new IllegalArgumentException("Lead with this RemoteJID already exists");
        }

        Lead lead = Lead.builder()
                .name(dto.getName())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .remoteJid(dto.getRemoteJid())
                .status(dto.getStatus() != null ? dto.getStatus() : Lead.LeadStatus.NEW)
                .leadSource(dto.getLeadSource())
                .leadType(dto.getLeadType())
                .behavioralScore(30)
                .profileScore(50)
                .scoringVersion(1)
                .matrixQuadrant(Lead.MatrixQuadrant.Q4_COLD)
                .build();

        Lead saved = leadRepository.save(lead);
        return mapToDTO(saved);
    }

    @Transactional
    public void registerInteraction(InteractionRequestDTO dto) {
        // Delegate complex logic to the Scoring Engine
        leadScoringService.processInteraction(
                dto.getLeadId(),
                dto.getType(),
                dto.getValue(),
                dto.getMetadata());
    }

    public List<LeadResponseDTO> getAllLeads() {
        return leadRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public LeadResponseDTO getLeadById(UUID id) {
        return leadRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found"));
    }

    private LeadResponseDTO mapToDTO(Lead lead) {
        return LeadResponseDTO.builder()
                .id(lead.getId())
                .name(lead.getName())
                .phone(lead.getPhone())
                .email(lead.getEmail())
                .remoteJid(lead.getRemoteJid())
                .status(lead.getStatus())
                .leadTemperature(lead.getLeadTemperature())
                .behavioralScore(lead.getBehavioralScore())
                .profileScore(lead.getProfileScore())
                .matrixQuadrant(lead.getMatrixQuadrant())
                .lastInteractionAt(lead.getLastInteractionAt())
                .leadSource(lead.getLeadSource())
                .leadType(lead.getLeadType())
                .createdAt(lead.getCreatedAt())
                .updatedAt(lead.getUpdatedAt())
                .build();
    }
}
