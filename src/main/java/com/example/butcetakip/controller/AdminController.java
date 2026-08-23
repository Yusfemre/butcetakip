package com.example.butcetakip.controller;

import com.example.butcetakip.dto.UserDTO;
import com.example.butcetakip.dto.TransactionDTO;
import com.example.butcetakip.entity.Role;
import com.example.butcetakip.service.TransactionService;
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
    private final TransactionService transactionService;

    public AdminController(UserService userService, TransactionService transactionService) {
        this.userService = userService;
        this.transactionService = transactionService;
    }

    @PostMapping("/users")
    public ResponseEntity<UserDTO.Response> createUser(@Valid @RequestBody UserDTO.Request request, @RequestParam(defaultValue = "ROLE_USER") Role role) {
        UserDTO.Response response = userService.createUser(request, role);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO.Response>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserDTO.Response> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO.Request request, @RequestParam(required = false) Role role) {
        return ResponseEntity.ok(userService.updateUser(id, request, role));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionDTO.Response>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> deleteTransactionAsAdmin(@PathVariable Long id) {
        transactionService.deleteTransactionAsAdmin(id);
        return ResponseEntity.noContent().build();
    }
}
