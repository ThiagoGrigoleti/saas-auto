package com.vehicledealer.financial.features.bank;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankService {

    private final BankRepository bankRepository;

    @Cacheable("banks")
    @Transactional(readOnly = true)
    public List<Bank> findAll() {
        return bankRepository.findAll();
    }

    @Cacheable(value = "banks", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Bank> findById(UUID id) {
        return bankRepository.findById(id);
    }

    @CacheEvict(value = "banks", allEntries = true)
    @Transactional
    public Bank create(Bank bank) {
        if (bankRepository.existsByFebrabanCode(bank.getFebrabanCode())) {
            throw new IllegalArgumentException("Bank with this FEBRABAN code already exists");
        }
        return bankRepository.save(bank);
    }

    @CacheEvict(value = "banks", allEntries = true)
    @Transactional
    public Optional<Bank> update(UUID id, Bank bankDetails) {
        return bankRepository.findById(id)
                .map(bank -> {
                    bank.setName(bankDetails.getName());
                    bank.setFebrabanCode(bankDetails.getFebrabanCode());
                    bank.setActive(bankDetails.isActive());
                    return bankRepository.save(bank);
                });
    }

    @CacheEvict(value = "banks", allEntries = true)
    @Transactional
    public void delete(UUID id) {
        bankRepository.deleteById(id);
    }
}
