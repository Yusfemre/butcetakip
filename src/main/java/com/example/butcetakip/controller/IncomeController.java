package com.example.butcetakip.controller;

import com.example.butcetakip.dto.IncomeRequest;
import com.example.butcetakip.dto.IncomeResponse;
import com.example.butcetakip.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;

    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> addIncome(@Valid @RequestBody IncomeRequest request, Authentication authentication) {
        IncomeResponse response = incomeService.addIncome(authentication.getName(), request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<IncomeResponse>> getUserIncomes(Authentication authentication) {
        return ResponseEntity.ok(incomeService.getUserIncomes(authentication.getName()));
    }
}
