package com.vehicledealer.lead.features.lead;

import com.vehicledealer.lead.features.integration.InventoryClient;
import com.vehicledealer.lead.features.integration.dto.VehicleSimpleDTO;
import com.vehicledealer.lead.features.lead.dto.LeadFilterRequest;
import com.vehicledealer.lead.features.lead.dto.LeadRequestDTO;
import com.vehicledealer.lead.features.lead.dto.LeadResponseDTO;
import com.vehicledealer.lead.features.lead.Lead.LeadStatus;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeadService {

    private static final String LEAD_NOT_FOUND = "Lead not found";

    private final LeadRepository leadRepository;
    private final InventoryClient inventoryClient;

    @Transactional
    public LeadResponseDTO createLead(LeadRequestDTO request, String tenantId) {
        Lead lead = request.toEntity(tenantId);

        lead.setScore(calculateInitialScore(lead));
        
        Lead saved = leadRepository.save(lead);
        log.info("Lead created with ID: {}", saved.getId());
        return LeadResponseDTO.fromEntity(saved);
    }

    @CircuitBreaker(name = "inventoryClient", fallbackMethod = "getLeadByIdFallback")
    @Transactional(readOnly = true)
    public LeadResponseDTO getLeadById(String id, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));

        VehicleSimpleDTO vehicle = null;
        if (lead.getVehicleId() != null) {
            vehicle = inventoryClient.getVehicleById(UUID.fromString(lead.getVehicleId()));
        }

        return LeadResponseDTO.fromEntity(lead, vehicle);
    }

    @Transactional(readOnly = true)
    public LeadResponseDTO getLeadByIdFallback(String id, String tenantId, Throwable t) {
        log.warn("Fallback triggered for getLeadById, inventory-service unavailable: {}", t.getMessage());
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));

        VehicleSimpleDTO fallback = lead.getVehicleId() != null
                ? new VehicleSimpleDTO(null, "Indisponivel", "Tente novamente mais tarde", null)
                : null;

        return LeadResponseDTO.fromEntity(lead, fallback);
    }

    @Transactional
    public LeadResponseDTO updateLead(String id, LeadRequestDTO request, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));

        updateLeadFromRequest(lead, request);
        Lead saved = leadRepository.save(lead);
        return LeadResponseDTO.fromEntity(saved);
    }

    @Transactional
    public void deleteLead(String id, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));


        lead.setStatus(LeadStatus.ARCHIVED);
        leadRepository.save(lead);

    }

    @Transactional(readOnly = true)
    public Page<LeadResponseDTO> listLeads(LeadFilterRequest filter, Pageable pageable, String tenantId) {
        Specification<Lead> spec = createSpecification(filter, tenantId);
        return leadRepository.findAll(spec, pageable)
                .map(LeadResponseDTO::fromEntity);
    }

    @Transactional
    public LeadResponseDTO updateLeadStatus(String id, LeadStatus status, String notes, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        lead.setStatus(status);
        if (StringUtils.hasText(notes)) {

            String currentNotes = lead.getNotes() != null ? lead.getNotes() : "";
            lead.setNotes(currentNotes + "\n[" + LocalDateTime.now() + "] Status change to " + status + ": " + notes);
        }
        
        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponseDTO assignLead(String id, String sellerId, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        lead.setAssignedToId(sellerId);

        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponseDTO addTags(String id, List<String> tags, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        if (tags != null) {
            tags.forEach(lead::addTag);
        }
        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponseDTO removeTags(String id, List<String> tags, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        if (tags != null) {
            tags.forEach(lead::removeTag);
        }
        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponseDTO scheduleFollowUp(String id, LocalDateTime followUpDate, String notes, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        lead.setNextFollowupDate(followUpDate);
        if (StringUtils.hasText(notes)) {
             String currentNotes = lead.getNotes() != null ? lead.getNotes() : "";
             lead.setNotes(currentNotes + "\n[" + LocalDateTime.now() + "] Follow-up scheduled: " + notes);
        }
        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    @Transactional(readOnly = true)
    public List<LeadResponseDTO> getPendingFollowUps(String assignedToId, String tenantId) {
        return leadRepository.findPendingFollowUps(assignedToId, tenantId, LocalDateTime.now())
                .stream()
                .map(LeadResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLeadStatistics(LocalDateTime from, LocalDateTime to, String tenantId) {

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", leadRepository.count());
        return stats;
    }

    @Transactional
    public Map<String, Object> bulkImportLeads(List<LeadRequestDTO> leads, String tenantId) {
        int successful = 0;
        int failed = 0;
        for (LeadRequestDTO dto : leads) {
            try {
                Lead lead = dto.toEntity(tenantId);
                lead.setScore(calculateInitialScore(lead));
                leadRepository.save(lead);
                successful++;
            } catch (Exception e) {
                failed++;
                log.error("Failed to import lead: {}", dto.email(), e);
            }
        }
        return Map.of("imported", successful, "failed", failed);
    }

    @Transactional
    public Map<String, Object> convertLead(String id, String vehicleId, String notes, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        lead.setStatus(LeadStatus.WON);
        lead.setConversionDate(LocalDateTime.now());
        if (vehicleId != null) lead.setVehicleId(vehicleId);
        
        leadRepository.save(lead);
        return Map.of("status", "converted", "leadId", id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLeadHistory(String id, String tenantId) {
        leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));

        return Map.of("leadId", id, "history", "Not implemented yet");
    }

    @Transactional
    public LeadResponseDTO recalculateScore(String id, String tenantId) {
        Lead lead = leadRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new EntityNotFoundException(LEAD_NOT_FOUND));
        
        lead.setScore(calculateInitialScore(lead));
        return LeadResponseDTO.fromEntity(leadRepository.save(lead));
    }

    private int calculateInitialScore(Lead lead) {
        int score = 0;
        if (StringUtils.hasText(lead.getEmail())) score += 10;
        if (StringUtils.hasText(lead.getPhone())) score += 20;
        if (lead.getBudgetMin() != null) score += 10;
        return score;
    }

    private Specification<Lead> createSpecification(LeadFilterRequest filter, String tenantId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("tenantId"), tenantId));

            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.source() != null) {
                predicates.add(cb.equal(root.get("source"), filter.source()));
            }

            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void updateLeadFromRequest(Lead lead, LeadRequestDTO request) {
        lead.setFirstName(request.firstName());
        lead.setLastName(request.lastName());
        lead.setEmail(request.email());
        lead.setPhone(request.phone());
        lead.setAlternativePhone(request.alternativePhone());
        lead.setNotes(request.notes());
        lead.setInterestedVehicleType(request.interestedVehicleType());
        lead.setBudgetMin(request.budgetMin());
        lead.setBudgetMax(request.budgetMax());
        lead.setFinancingNeeded(request.financingNeeded());

    }
}