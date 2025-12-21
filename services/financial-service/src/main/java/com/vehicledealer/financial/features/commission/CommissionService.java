package com.vehicledealer.financial.features.commission;

import com.vehicledealer.financial.features.bank.Bank;
import com.vehicledealer.financial.features.bank.BankRepository;
import com.vehicledealer.financial.shared.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommissionService {

    private final CommissionRepository commissionRepository;
    private final BankRepository bankRepository;

    @Transactional
    public CommissionTable createTable(UUID bankId, CommissionTable newTable) {
        Bank bank = bankRepository.findById(bankId)
                .orElseThrow(() -> new IllegalArgumentException("Bank not found"));
        

        newTable.setBank(bank);
        

        String currentTenant = TenantContext.getTenantId();
        

        if (commissionRepository.hasOverlap(bankId, currentTenant, newTable.getValidFrom(), newTable.getValidTo())) {
            throw new IllegalArgumentException("Commission Table overlaps with an existing period.");
        }

        return commissionRepository.save(newTable);
    }

    public CommissionTable findTableForDate(UUID bankId, LocalDate date) {
        return commissionRepository.findActiveTableForBankAndDate(bankId, date)
                .orElseThrow(() -> new IllegalArgumentException("No active commission table found for this Bank and Date"));
    }
}
