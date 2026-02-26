package com.vehicledealer.financial.features.bank;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/banks")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;

    @GetMapping
    public List<Bank> getAll() {
        return bankService.findAll();
    }

    @PostMapping
    public ResponseEntity<Bank> create(@RequestBody @Valid Bank bank) {
        return ResponseEntity.ok(bankService.create(bank));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bank> update(@PathVariable UUID id, @RequestBody @Valid Bank bankDetails) {
        return bankService.update(id, bankDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
