package com.example.butcetakip.repository;

import com.example.butcetakip.entity.IncomeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncomeRecordRepository extends JpaRepository<IncomeRecord, Long> {
    List<IncomeRecord> findByUserId(Long userId);
    List<IncomeRecord> findByUserIdAndSource(Long userId, String source);
}
