package com.library.borrow_service.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookOverdueEvent {

    private String eventId;
    private String eventType;
    private Long borrowRecordId;
    private Long userId;
    private Long bookId;
    private LocalDate dueReturnDate;
    private LocalDate eventDate;

    private int warningCount;
}