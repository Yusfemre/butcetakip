package com.example.butcetakip.controller;

import com.example.butcetakip.dto.TransactionDTO;
import com.example.butcetakip.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionDTO.Response> createTransaction(@Valid @RequestBody TransactionDTO.Request request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        TransactionDTO.Response response = transactionService.createTransaction(request, auth.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TransactionDTO.Response>> getMyTransactions() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(transactionService.getMyTransactions(auth.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionDTO.Response> updateTransaction(@PathVariable Long id, @Valid @RequestBody TransactionDTO.Request request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        TransactionDTO.Response response = transactionService.updateTransaction(id, request, auth.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        transactionService.deleteTransaction(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/analysis")
    public ResponseEntity<Map<String, String>> getAnalysis() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String text = transactionService.getAnalysisText(auth.getName());
        return ResponseEntity.ok(Map.of("message", text));
    }
}
