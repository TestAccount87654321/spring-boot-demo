package com.example.bookstore.exception;

/**
 * Domain exception for a uniqueness conflict (duplicate ISBN or
 * email). Mapped to HTTP 409 Conflict by the GlobalExceptionHandler.
 * The service checks first for a friendly message; the DB unique
 * constraint is the backstop against races.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
