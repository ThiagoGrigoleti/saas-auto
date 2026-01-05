package com.vehicledealer.financial.features.bank;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/banks")
@RequiredArgsConstructor
public class BankController {

    private final BankRepository bankRepository;

    @GetMapping
    public List<Bank> getAll() {
        return bankRepository.findAll();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Bank> create(@RequestBody @Valid Bank bank) {
        if (bankRepository.existsByFebrabanCode(bank.getFebrabanCode())) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(bankRepository.save(bank));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<Bank> update(@PathVariable UUID id, @RequestBody @Valid Bank bankDetails) {
        return bankRepository.findById(id)
                .map(bank -> {
                    bank.setName(bankDetails.getName());
                    bank.setFebrabanCode(bankDetails.getFebrabanCode());
                    bank.setActive(bankDetails.isActive());
                    return ResponseEntity.ok(bankRepository.save(bank));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
