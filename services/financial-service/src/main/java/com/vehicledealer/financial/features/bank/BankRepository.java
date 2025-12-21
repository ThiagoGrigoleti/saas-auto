package com.vehicledealer.financial.features.bank;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BankRepository extends JpaRepository<Bank, UUID> {
    boolean existsByFebrabanCode(String febrabanCode);
}
