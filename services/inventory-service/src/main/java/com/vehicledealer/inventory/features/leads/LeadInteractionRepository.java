package com.vehicledealer.inventory.features.leads;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeadInteractionRepository extends JpaRepository<LeadInteraction, UUID> {

        @Query("SELECT i FROM LeadInteraction i WHERE i.lead.id = :leadId AND i.createdAt > :windowStart")
        List<LeadInteraction> findRecentInteractions(@Param("leadId") UUID leadId,
                        @Param("windowStart") LocalDateTime windowStart);

        // Para debounce: busca interações recentes desse tipo para checagem em memória
        List<LeadInteraction> findByLeadIdAndTypeAndCreatedAtAfter(UUID leadId, LeadInteraction.InteractionType type,
                        LocalDateTime since);

        void deleteByCreatedAtBefore(LocalDateTime date);
}
