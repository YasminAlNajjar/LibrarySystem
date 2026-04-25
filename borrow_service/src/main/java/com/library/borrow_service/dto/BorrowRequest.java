package com.library.borrow_service.dto;


import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long bookId;
}
