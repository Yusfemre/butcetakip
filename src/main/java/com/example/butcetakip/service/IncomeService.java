package com.example.butcetakip.service;

import com.example.butcetakip.dto.IncomeRequest;
import com.example.butcetakip.dto.IncomeResponse;
import com.example.butcetakip.entity.IncomeRecord;
import com.example.butcetakip.entity.User;
import com.example.butcetakip.repository.IncomeRecordRepository;
import com.example.butcetakip.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IncomeService {

    private final IncomeRecordRepository incomeRecordRepository;
    private final UserRepository userRepository;

    public IncomeService(IncomeRecordRepository incomeRecordRepository, UserRepository userRepository) {
        this.incomeRecordRepository = incomeRecordRepository;
        this.userRepository = userRepository;
    }

    public IncomeResponse addIncome(String username, IncomeRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        IncomeRecord record = new IncomeRecord();
        record.setAmount(request.getAmount());
        record.setSource(request.getSource());
        record.setDescription(request.getDescription());
        record.setDate(request.getDate());
        record.setUser(user);

        IncomeRecord saved = incomeRecordRepository.save(record);
        return mapToResponse(saved);
    }

    public List<IncomeResponse> getUserIncomes(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return incomeRecordRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<IncomeResponse> getAllIncomes() {
        return incomeRecordRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private IncomeResponse mapToResponse(IncomeRecord record) {
        IncomeResponse response = new IncomeResponse();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setSource(record.getSource());
        response.setDescription(record.getDescription());
        response.setDate(record.getDate());
        if(record.getUser() != null) {
            response.setUsername(record.getUser().getUsername());
        }
        return response;
    }
}
