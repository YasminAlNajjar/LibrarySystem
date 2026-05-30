package com.library.borrow_service.scheduler;

import com.library.borrow_service.dto.BookOverdueEvent;
import com.library.borrow_service.entity.BorrowRecord;
import com.library.borrow_service.producer.BookOverdueProducer;
import com.library.borrow_service.repository.BorrowRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OverdueBookScheduler {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BookOverdueProducer bookOverdueProducer;

    // For testing: runs every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void checkOverdueBooks() {

        LocalDate today = LocalDate.now();
        System.out.println("Scheduler is running. Today = " + today);


        List<BorrowRecord> overdueRecords =
                borrowRecordRepository.findByReturnedFalseAndDueReturnDateBefore(today);
        System.out.println("Overdue records found: " + overdueRecords.size());

        for (BorrowRecord record : overdueRecords) {

            if (record.getWarningCount() >= 3) {
                continue;
            }

            boolean shouldSendWarning =
                    record.getLastWarningDate() == null ||
                    !record.getLastWarningDate().isAfter(today.minusDays(2));

            if (!shouldSendWarning) {
                continue;
            }

            int newWarningCount = record.getWarningCount() + 1;

            BookOverdueEvent event = BookOverdueEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("BOOK_OVERDUE")
                    .borrowRecordId(record.getId())
                    .userId(record.getUserId())
                    .bookId(record.getBookId())
                    .dueReturnDate(record.getDueReturnDate())
                    .eventDate(today)
                    .warningCount(newWarningCount)
                    .build();

            bookOverdueProducer.sendBookOverdueEvent(event);

            record.setWarningCount(newWarningCount);
            record.setLastWarningDate(today);

            borrowRecordRepository.save(record);

            System.out.println(
                    "Automatic overdue warning sent. BorrowRecordId: "
                            + record.getId()
                            + ", Warning Count: "
                            + newWarningCount
            );
        }
    }
}