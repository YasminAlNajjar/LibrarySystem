package com.library.borrow_service.producer;

import com.library.borrow_service.dto.BookOverdueEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookOverdueProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private static final String TOPIC = "book-overdue-events";

    public void sendBookOverdueEvent(BookOverdueEvent event) {

        String message = "{"
                + "\"eventId\":\"" + event.getEventId() + "\","
                + "\"eventType\":\"" + event.getEventType() + "\","
                + "\"borrowRecordId\":" + event.getBorrowRecordId() + ","
                + "\"userId\":" + event.getUserId() + ","
                + "\"bookId\":" + event.getBookId() + ","
                + "\"dueReturnDate\":\"" + event.getDueReturnDate() + "\","
                + "\"eventDate\":\"" + event.getEventDate() + "\","
                + "\"warningCount\":" + event.getWarningCount()
                + "}";


        kafkaTemplate.send(TOPIC, message);

        //System.out.println("DEBUG borrowRecordId = " + event.getBorrowRecordId());
        //System.out.println("DEBUG userId = " + event.getUserId());
        //System.out.println("DEBUG bookId = " + event.getBookId());

        System.out.println("New Book overdue event sent: " + message);
    }
}