package com.example.butcetakip.controller;

import com.example.butcetakip.dto.SavingsGoalDTO;
import com.example.butcetakip.service.SavingsGoalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    public SavingsGoalController(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
    }

    @PostMapping
    public ResponseEntity<SavingsGoalDTO.Response> createGoal(@Valid @RequestBody SavingsGoalDTO.Request request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(savingsGoalService.createGoal(request, auth.getName()));
    }

    @GetMapping
    public ResponseEntity<List<SavingsGoalDTO.Response>> getMyGoals() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(savingsGoalService.getMyGoals(auth.getName()));
    }

    @PostMapping("/{id}/add")
    public ResponseEntity<SavingsGoalDTO.Response> addFunds(@PathVariable Long id, @RequestBody Map<String, BigDecimal> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return ResponseEntity.ok(savingsGoalService.addFunds(id, payload.get("amount"), auth.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        savingsGoalService.deleteGoal(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
