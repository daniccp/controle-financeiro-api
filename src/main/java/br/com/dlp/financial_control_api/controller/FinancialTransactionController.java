package br.com.dlp.financial_control_api.controller;

import br.com.dlp.financial_control_api.dto.FinancialTransactionRequest;
import br.com.dlp.financial_control_api.dto.FinancialTransactionResponse;
import br.com.dlp.financial_control_api.service.FinancialTransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class FinancialTransactionController {

    private final FinancialTransactionService service;

    @PostMapping
    public ResponseEntity<FinancialTransactionResponse> create(
            @Valid @RequestBody FinancialTransactionRequest dto) {
        FinancialTransactionResponse response = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<FinancialTransactionResponse>> findAll(Pageable pageable) {
        Page<FinancialTransactionResponse> transactions = service.findAll(pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FinancialTransactionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinancialTransactionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody FinancialTransactionRequest dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PatchMapping("/{id}/pay")
    public ResponseEntity<FinancialTransactionResponse> markAsPaid(@PathVariable Long id) {
        return ResponseEntity.ok(service.markAsPaid(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}

