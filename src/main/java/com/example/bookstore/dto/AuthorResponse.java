package com.example.bookstore.dto;

import java.time.LocalDateTime;

/**
 * Outbound DTO. Entities are never returned from controllers: the
 * response shape is a contract, and exposing the entity would leak
 * internals (and risk lazy-loading / recursion problems in Jackson).
 */
public record AuthorResponse(
        Long id,
        String name,
        String email,
        String bio,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
