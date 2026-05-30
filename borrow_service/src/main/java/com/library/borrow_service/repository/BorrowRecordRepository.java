package com.library.borrow_service.repository;


import com.library.borrow_service.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDate;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserId(Long userId);
    List<BorrowRecord> findByReturnedFalseAndDueReturnDateBefore(LocalDate today);
}
