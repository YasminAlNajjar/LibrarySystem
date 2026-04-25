package com.library.book_service.service;

import com.library.book_service.dto.BookRequest;
import com.library.book_service.dto.BookResponse;

import java.util.List;

public interface BookService {
    BookResponse addBook(BookRequest request);
    List<BookResponse> getAllBooks();
    BookResponse getBookById(Long id);
    BookResponse updateBook(Long id, BookRequest request);
    void deleteBook(Long id);
}
