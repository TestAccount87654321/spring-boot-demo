package com.example.bookstore.mapper;

import com.example.bookstore.dto.BookRequest;
import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import org.springframework.stereotype.Component;

/**
 * The mapper does NOT look up the Author — that is the service's job
 * (it owns the transaction and the not-found handling). The mapper
 * only assembles objects from values it is given.
 */
@Component
public class BookMapper {

    public Book toEntity(BookRequest request, Author author) {
        return Book.builder()
                .title(request.title())
                .isbn(request.isbn())
                .price(request.price())
                .publishedDate(request.publishedDate())
                .author(author)
                .build();
    }

    public BookResponse toResponse(Book book) {
        // Accessing book.getAuthor() here is safe: the service runs
        // inside a transaction, so the LAZY author proxy resolves.
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getPrice(),
                book.getPublishedDate(),
                book.getAuthor().getId(),
                book.getAuthor().getName(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }

    /** Full replace (PUT semantics): overwrite every mutable field, including the author. */
    public void updateEntity(Book book, BookRequest request, Author author) {
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPrice(request.price());
        book.setPublishedDate(request.publishedDate());
        book.setAuthor(author);
    }
}
