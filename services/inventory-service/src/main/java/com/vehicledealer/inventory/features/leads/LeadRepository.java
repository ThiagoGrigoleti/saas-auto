package com.vehicledealer.inventory.features.leads;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID> {
    Optional<Lead> findByRemoteJid(String remoteJid);

    @Query("SELECT l FROM Lead l WHERE l.lastInteractionAt > :cutoffDate")
    List<Lead> findActiveLeadsSince(LocalDateTime cutoffDate);
}
