package com.example.butcetakip.service;

import com.example.butcetakip.dto.SavingsGoalDTO;
import com.example.butcetakip.entity.SavingsGoal;
import com.example.butcetakip.entity.User;
import com.example.butcetakip.repository.SavingsGoalRepository;
import com.example.butcetakip.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SavingsGoalService {

    private final SavingsGoalRepository savingsGoalRepository;
    private final UserRepository userRepository;

    public SavingsGoalService(SavingsGoalRepository savingsGoalRepository, UserRepository userRepository) {
        this.savingsGoalRepository = savingsGoalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SavingsGoalDTO.Response createGoal(SavingsGoalDTO.Request request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        SavingsGoal goal = new SavingsGoal();
        goal.setGoalName(request.getGoalName());
        goal.setTargetAmount(request.getTargetAmount());
        goal.setCurrentAmount(BigDecimal.ZERO);
        goal.setUser(user);

        return mapToResponse(savingsGoalRepository.save(goal));
    }

    public List<SavingsGoalDTO.Response> getMyGoals(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        return savingsGoalRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public SavingsGoalDTO.Response addFunds(Long id, BigDecimal amount, String username) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hedef bulunamadı"));

        if (!goal.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Yetkiniz yok");
        }

        goal.setCurrentAmount(goal.getCurrentAmount().add(amount));
        return mapToResponse(savingsGoalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(Long id, String username) {
        SavingsGoal goal = savingsGoalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hedef bulunamadı"));

        if (!goal.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Yetkiniz yok");
        }
        savingsGoalRepository.delete(goal);
    }

    private SavingsGoalDTO.Response mapToResponse(SavingsGoal goal) {
        SavingsGoalDTO.Response response = new SavingsGoalDTO.Response();
        response.setId(goal.getId());
        response.setGoalName(goal.getGoalName());
        response.setTargetAmount(goal.getTargetAmount());
        response.setCurrentAmount(goal.getCurrentAmount());

        double percentage = 0;
        if (goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            percentage = goal.getCurrentAmount().divide(goal.getTargetAmount(), 4, RoundingMode.HALF_UP).doubleValue() * 100;
        }
        response.setProgressPercentage(Math.min(percentage, 100.0)); // Max 100%

        return response;
    }
}
