package com.example.bookstore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Outbound DTO. The author is flattened to authorId + authorName —
 * enough for a client to display, without embedding (and
 * serialising) the whole Author entity or its lazy proxy.
 */
public record BookResponse(
        Long id,
        String title,
        String isbn,
        BigDecimal price,
        LocalDate publishedDate,
        Long authorId,
        String authorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
