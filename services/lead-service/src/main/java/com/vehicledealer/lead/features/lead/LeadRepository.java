package com.vehicledealer.lead.features.lead;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, String>, JpaSpecificationExecutor<Lead> {

    @EntityGraph(attributePaths = {"tags"})
    Optional<Lead> findByIdAndTenantId(String id, String tenantId);

    @Query("""
        SELECT l FROM Lead l
        WHERE l.tenantId = :tenantId
          AND l.nextFollowupDate <= :now
          AND l.status NOT IN (com.vehicledealer.lead.features.lead.Lead.LeadStatus.WON,
                               com.vehicledealer.lead.features.lead.Lead.LeadStatus.LOST,
                               com.vehicledealer.lead.features.lead.Lead.LeadStatus.ARCHIVED)
          AND (:assignedToId IS NULL OR l.assignedToId = :assignedToId)
        ORDER BY l.nextFollowupDate ASC
    """)
    List<Lead> findPendingFollowUps(String assignedToId, String tenantId, LocalDateTime now);

    Optional<Lead> findByPhoneAndTenantId(String phone, String tenantId);
}
