package com.vehicledealer.financial.features.commission;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommissionRepository extends JpaRepository<CommissionTable, UUID> {

    @Cacheable(value = "activeTables", key = "#tenantId")
    @Query("SELECT t FROM CommissionTable t JOIN FETCH t.bank WHERE t.tenantId = :tenantId AND t.active = true")
    List<CommissionTable> findAllActiveByTenant(String tenantId);

    @Override
    @CacheEvict(value = "activeTables", key = "#entity.tenantId")
    <S extends CommissionTable> S save(S entity);

    @Override
    @CacheEvict(value = "activeTables", key = "#entity.tenantId")
    void delete(CommissionTable entity);

    @Query("""
        SELECT COUNT(t) > 0 FROM CommissionTable t
        WHERE t.bank.id = :bankId
        AND t.tenantId = :tenantId
        AND (
            (:newStart BETWEEN t.validFrom AND t.validTo) OR
            (:newEnd BETWEEN t.validFrom AND t.validTo) OR
            (t.validFrom BETWEEN :newStart AND :newEnd)
        )
    """)
    boolean hasOverlap(UUID bankId, String tenantId, LocalDate newStart, LocalDate newEnd);

    @Query("""
        SELECT t FROM CommissionTable t
        JOIN FETCH t.coefficients
        WHERE t.bank.id = :bankId
        AND :saleDate BETWEEN t.validFrom AND t.validTo
        AND t.active = true
    """)
    Optional<CommissionTable> findActiveTableForBankAndDate(UUID bankId, LocalDate saleDate);
}
