package com.example.butcetakip.service;

import com.example.butcetakip.entity.TransactionRecord;
import com.example.butcetakip.repository.TransactionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ScheduledTasks {

    private final TransactionRepository transactionRepository;

    public ScheduledTasks(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Her ayın 1'inde gece yarısı çalışır
    @Scheduled(cron = "0 0 0 1 * ?")
    public void processRecurringTransactions() {
        System.out.println("Cron Job Tetiklendi: Tekrarlayan işlemler bu ay için kopyalanıyor...");
        
        List<TransactionRecord> allRecords = transactionRepository.findAll();
        
        for (TransactionRecord record : allRecords) {
            if (record.isRecurring()) {
                // Sadece son bir ay içinde değil, her ayın 1'inde önceki kaydın bir kopyasını bu aya ekleriz
                // Mantık basitleştirilmiş hali:
                TransactionRecord newRecord = new TransactionRecord();
                newRecord.setAmount(record.getAmount());
                newRecord.setCategory(record.getCategory());
                newRecord.setType(record.getType());
                newRecord.setDescription(record.getDescription() + " (Otomatik Tekrar)");
                newRecord.setDate(LocalDate.now()); // Bugünün tarihiyle ekle
                newRecord.setUser(record.getUser());
                newRecord.setRecurring(true); // Gelecek ay da kopyalansın diye
                
                // Eski kaydın tekrarlamasını kapatabiliriz veya açık bırakırız. 
                // Gerçek hayatta daha kompleks (hangi ay tekrarlandı) tablo tutulur ama şimdilik basitleştiriyoruz.
                record.setRecurring(false); // Sadece 1 kez önceki kaydı iptal edip yeni aya geçiriyoruz ki sonsuz döngü olmasın.
                
                transactionRepository.save(record);
                transactionRepository.save(newRecord);
                System.out.println("Otomatik İşlem Eklendi: " + newRecord.getDescription());
            }
        }
    }
}
