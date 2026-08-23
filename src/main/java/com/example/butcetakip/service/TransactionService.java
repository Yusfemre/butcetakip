package com.example.butcetakip.service;

import com.example.butcetakip.dto.TransactionDTO;
import com.example.butcetakip.entity.TransactionRecord;
import com.example.butcetakip.entity.User;
import com.example.butcetakip.repository.TransactionRepository;
import com.example.butcetakip.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TransactionDTO.Response createTransaction(TransactionDTO.Request request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        TransactionRecord record = new TransactionRecord();
        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDescription(request.getDescription());
        record.setDate(request.getDate());
        record.setRecurring(request.isRecurring());
        record.setUser(user);

        TransactionRecord saved = transactionRepository.save(record);
        return mapToResponse(saved);
    }

    public List<TransactionDTO.Response> getMyTransactions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        return transactionRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public String getAnalysisText(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        List<TransactionRecord> expenses = transactionRepository.findByUserIdAndType(user.getId(), "GİDER");
        if (expenses.isEmpty()) {
            return "Henüz harcama yapmadığınız için analiz oluşturulamadı.";
        }

        BigDecimal totalExpense = expenses.stream()
                .map(TransactionRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> categorySums = expenses.stream()
                .collect(Collectors.groupingBy(TransactionRecord::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, TransactionRecord::getAmount, BigDecimal::add)));

        String topCategory = "";
        BigDecimal maxAmount = BigDecimal.ZERO;

        for (Map.Entry<String, BigDecimal> entry : categorySums.entrySet()) {
            if (entry.getValue().compareTo(maxAmount) > 0) {
                maxAmount = entry.getValue();
                topCategory = entry.getKey();
            }
        }

        double percentage = maxAmount.divide(totalExpense, 4, RoundingMode.HALF_UP).doubleValue() * 100;
        return String.format("Bu ay en çok '%s' kategorisine para harcadınız (%%%.1f).", topCategory, percentage);
    }

    public List<TransactionDTO.Response> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionDTO.Response updateTransaction(Long id, TransactionDTO.Request request, String username) {
        TransactionRecord record = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kayıt bulunamadı"));

        // Sadece kendi kaydını güncelleyebilir veya Admin olabilir
        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Bu kaydı güncelleme yetkiniz yok.");
        }

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory());
        record.setDescription(request.getDescription());
        record.setDate(request.getDate());
        record.setRecurring(request.isRecurring());

        TransactionRecord updated = transactionRepository.save(record);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteTransaction(Long id, String username) {
        TransactionRecord record = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Kayıt bulunamadı"));

        if (!record.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Bu kaydı silme yetkiniz yok.");
        }

        transactionRepository.delete(record);
    }

    @Transactional
    public void deleteTransactionAsAdmin(Long id) {
        transactionRepository.deleteById(id);
    }

    private TransactionDTO.Response mapToResponse(TransactionRecord record) {
        TransactionDTO.Response response = new TransactionDTO.Response();
        response.setId(record.getId());
        response.setAmount(record.getAmount());
        response.setType(record.getType());
        response.setCategory(record.getCategory());
        response.setDescription(record.getDescription());
        response.setDate(record.getDate());
        response.setRecurring(record.isRecurring());
        if(record.getUser() != null) {
            response.setUsername(record.getUser().getUsername());
        }
        return response;
    }
}
