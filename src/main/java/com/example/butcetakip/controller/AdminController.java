package com.example.butcetakip.controller;

import com.example.butcetakip.dto.UserRequest;
import com.example.butcetakip.dto.UserResponse;
import com.example.butcetakip.entity.Role;
import com.example.butcetakip.dto.ExpenseResponse;
import com.example.butcetakip.dto.IncomeResponse;
import com.example.butcetakip.service.ExpenseService;
import com.example.butcetakip.service.IncomeService;
import com.example.butcetakip.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    public AdminController(UserService userService, ExpenseService expenseService, IncomeService incomeService) {
        this.userService = userService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request, @RequestParam(defaultValue = "ROLE_USER") Role role) {
        UserResponse response = userService.createUser(request, role);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/expenses")
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    @GetMapping("/incomes")
    public ResponseEntity<List<IncomeResponse>> getAllIncomes() {
        return ResponseEntity.ok(incomeService.getAllIncomes());
    }
}
