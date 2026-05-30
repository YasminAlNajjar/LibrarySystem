package com.library.borrow_service.service;

import com.library.borrow_service.dto.BookResponse;
import com.library.borrow_service.dto.BorrowRequest;
import com.library.borrow_service.dto.BorrowResponse;
import com.library.borrow_service.dto.UserResponse;
import com.library.borrow_service.entity.BorrowRecord;
import com.library.borrow_service.repository.BorrowRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.library.borrow_service.dto.BookOverdueEvent;
import com.library.borrow_service.producer.BookOverdueProducer;
import java.util.UUID;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final RestTemplate restTemplate;
    private final BookOverdueProducer bookOverdueProducer;

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Value("${book.service.url}")
    private String bookServiceUrl;

    @Override
    public BorrowResponse borrowBook(BorrowRequest request) {

        UserResponse user = restTemplate.getForObject(
                userServiceUrl + "/api/users/" + request.getUserId(),
                UserResponse.class
        );

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        BookResponse book = restTemplate.getForObject(
                bookServiceUrl + "/api/books/" + request.getBookId(),
                BookResponse.class
        );

        if (book == null) {
            throw new RuntimeException("Book not found");
        }

        if (!book.getStatus().equalsIgnoreCase("AVAILABLE")) {
            throw new RuntimeException("Book is not available");
        }

        book.setStatus("BORROWED");

        restTemplate.put(
                bookServiceUrl + "/api/books/" + request.getBookId(),
                book
        );

        BorrowRecord record = BorrowRecord.builder()
                .userId(request.getUserId())
                .bookId(request.getBookId())
                .borrowDate(LocalDate.now())
                .dueReturnDate(LocalDate.now().plusWeeks(2))
                .returned(false)
                .build();

        BorrowRecord saved = borrowRecordRepository.save(record);

        return mapToResponse(saved);
    }

    @Override
    public BorrowResponse returnBook(Long borrowId) {

        BorrowRecord record = borrowRecordRepository.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));

        if (record.isReturned()) {
            throw new RuntimeException("Book already returned");
        }

        BookResponse book = restTemplate.getForObject(
                bookServiceUrl + "/api/books/" + record.getBookId(),
                BookResponse.class
        );

        if (book == null) {
            throw new RuntimeException("Book not found");
        }

        book.setStatus("AVAILABLE");

        restTemplate.put(
                bookServiceUrl + "/api/books/" + record.getBookId(),
                book
        );

        record.setReturned(true);

        BorrowRecord updated = borrowRecordRepository.save(record);

        return mapToResponse(updated);
    }

    @Override
    public BorrowResponse getBorrowRecordById(Long id) {
        BorrowRecord record = borrowRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));

        return mapToResponse(record);
    }

    @Override
    public List<BorrowResponse> getBorrowingsByUser(Long userId) {
        return borrowRecordRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private BorrowResponse mapToResponse(BorrowRecord record) {
        return BorrowResponse.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .bookId(record.getBookId())
                .borrowDate(record.getBorrowDate())
                .dueReturnDate(record.getDueReturnDate())
                .returned(record.isReturned())
                .build();
    }

    @Override
    public void sendOverdueEvent(Long borrowId) {

        BorrowRecord record = borrowRecordRepository.findById(borrowId)
                .orElseThrow(() -> new RuntimeException("Borrow record not found"));

        if (record.isReturned()) {
            throw new RuntimeException("Book already returned");
        }

        if (!record.getDueReturnDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Book is not overdue yet");
        }

        BookOverdueEvent event = BookOverdueEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("BOOK_OVERDUE")
                .borrowRecordId(record.getId())
                .userId(record.getUserId())
                .bookId(record.getBookId())
                .dueReturnDate(record.getDueReturnDate())
                .eventDate(LocalDate.now())
                .warningCount(record.getWarningCount() + 1)
                .build();

        bookOverdueProducer.sendBookOverdueEvent(event);
    }
}
