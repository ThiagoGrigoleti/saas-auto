package com.vehicledealer.inventory.features.communication;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LeadInteractionRepository extends JpaRepository<LeadInteraction, UUID> {
    // Basic finding logic if needed
}
