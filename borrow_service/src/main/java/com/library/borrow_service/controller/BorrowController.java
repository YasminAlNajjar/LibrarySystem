package com.library.borrow_service.controller;


import com.library.borrow_service.dto.BorrowRequest;
import com.library.borrow_service.dto.BorrowResponse;
import com.library.borrow_service.service.BorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrowings")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowResponse borrowBook(@Valid @RequestBody BorrowRequest request) {
        return borrowService.borrowBook(request);
    }

    @PutMapping("/{id}/return")
    public BorrowResponse returnBook(@PathVariable Long id) {
        return borrowService.returnBook(id);
    }

    @GetMapping("/{id}")
    public BorrowResponse getBorrowRecordById(@PathVariable Long id) {
        return borrowService.getBorrowRecordById(id);
    }

    @GetMapping("/user/{userId}")
    public List<BorrowResponse> getBorrowingsByUser(@PathVariable Long userId) {
        return borrowService.getBorrowingsByUser(userId);
    }

    @PostMapping("/{id}/overdue-event")
    @ResponseStatus(HttpStatus.OK)
    public void sendOverdueEvent(@PathVariable Long id) {
        borrowService.sendOverdueEvent(id);
    }
}
