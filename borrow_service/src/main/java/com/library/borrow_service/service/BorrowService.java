package com.library.borrow_service.service;


import com.library.borrow_service.dto.BorrowRequest;
import com.library.borrow_service.dto.BorrowResponse;

import java.util.List;

public interface BorrowService {

    BorrowResponse borrowBook(BorrowRequest request);

    BorrowResponse returnBook(Long borrowId);

    BorrowResponse getBorrowRecordById(Long id);

    List<BorrowResponse> getBorrowingsByUser(Long userId);

    void sendOverdueEvent(Long borrowId);}
