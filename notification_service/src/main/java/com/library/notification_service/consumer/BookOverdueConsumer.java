package com.library.notification_service.consumer;

import com.library.notification_service.entity.Notification;
import com.library.notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BookOverdueConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(
            topics = "book-overdue-events",
            groupId = "notification-service-group"
    )
    public void consume(String message) {

        System.out.println("Received overdue event: " + message);

        Long borrowRecordId = extractLong(message, "borrowRecordId");
        Long userId = extractLong(message, "userId");
        Long bookId = extractLong(message, "bookId");

        int warningCount = extractInt(message, "warningCount");

        String status;
        String notificationMessage;

        if (warningCount >= 3) {
            status = "MAX_WARNINGS_REACHED";
            notificationMessage = "Maximum warnings reached. Please return the book immediately.";
        } else {
            status = "WARNING_SENT";
            notificationMessage = "Your borrowed book is overdue. Please return it as soon as possible.";
        }

        Notification notification = Notification.builder()
                .borrowRecordId(borrowRecordId)
                .userId(userId)
                .bookId(bookId)
                .warningCount(warningCount)
                .notificationDate(LocalDate.now())
                .message(notificationMessage)
                .status(status)
                .build();

        notificationRepository.save(notification);

        System.out.println("Notification saved successfully.");
        System.out.println("Warning count: " + warningCount);
        System.out.println("Status: " + status);
    }

    private Long extractLong(String json, String field) {

        String search = "\"" + field + "\":";

        int start = json.indexOf(search);

        if (start == -1) {
            return null;
        }

        start += search.length();

        int end = json.indexOf(",", start);

        if (end == -1) {
            end = json.indexOf("}", start);
        }

        return Long.parseLong(json.substring(start, end).trim());
    }

    private int extractInt(String json, String field) {

        String search = "\"" + field + "\":";

        int start = json.indexOf(search);

        if (start == -1) {
            return 0;
        }

        start += search.length();

        int end = json.indexOf(",", start);

        if (end == -1) {
            end = json.indexOf("}", start);
        }

        return Integer.parseInt(
                json.substring(start, end).trim()
        );
    }
}