package com.example.butcetakip.service;

import com.example.butcetakip.dto.ExpenseRequest;
import com.example.butcetakip.dto.ExpenseResponse;
import com.example.butcetakip.entity.ExpenseRecord;
import com.example.butcetakip.entity.User;
import com.example.butcetakip.repository.ExpenseRecordRepository;
import com.example.butcetakip.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRecordRepository expenseRecordRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRecordRepository expenseRecordRepository, UserRepository userRepository) {
        this.expenseRecordRepository = expenseRecordRepository;
        this.userRepository = userRepository;
    }

    public ExpenseResponse addExpense(String username, ExpenseRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ExpenseRecord record = new ExpenseRecord();
        record.setAmount(request.getAmount());
        record.setCategory(request.getCategory());
        record.setDescription(request.getDescription());
        record.setDate(request.getDate());
        record.setUser(user);

        ExpenseRecord saved = expenseRecordRepository.save(record);
        return mapToResponse(saved);
    }

    public List<ExpenseResponse> getUserExpenses(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return expenseRecordRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ExpenseResponse> getAllExpenses() {
        return expenseRecordRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ExpenseResponse mapToResponse(ExpenseRecord record) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setCategory(record.getCategory());
        response.setDescription(record.getDescription());
        response.setDate(record.getDate());
        if(record.getUser() != null) {
            response.setUsername(record.getUser().getUsername());
        }
        return response;
    }
}
