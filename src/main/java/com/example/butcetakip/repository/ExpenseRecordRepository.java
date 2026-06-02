package com.example.butcetakip.repository;

import com.example.butcetakip.entity.ExpenseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRecordRepository extends JpaRepository<ExpenseRecord, Long> {
    List<ExpenseRecord> findByUserId(Long userId);
    List<ExpenseRecord> findByUserIdAndCategory(Long userId, String category);
}
