package com.example.bookstore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Inbound DTO for creating/updating a book. The author is referenced
 * by id only — the client never sends an Author object, and the
 * service resolves (and validates) the id against the repository.
 */
public record BookRequest(

        @NotBlank(message = "title must not be blank")
        @Size(max = 300, message = "title must be at most 300 characters")
        String title,

        @NotBlank(message = "isbn must not be blank")
        @Size(min = 10, max = 13, message = "isbn must be between 10 and 13 characters")
        String isbn,

        @NotNull(message = "price must not be null")
        @Positive(message = "price must be greater than zero")
        @DecimalMin(value = "0.01", message = "price must be at least 0.01")
        BigDecimal price,

        LocalDate publishedDate,

        @NotNull(message = "authorId must not be null")
        Long authorId
) {
}
