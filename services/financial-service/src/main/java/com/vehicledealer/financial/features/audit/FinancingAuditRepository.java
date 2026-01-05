package com.vehicledealer.financial.features.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FinancingAuditRepository extends JpaRepository<FinancingAudit, UUID> {
}
