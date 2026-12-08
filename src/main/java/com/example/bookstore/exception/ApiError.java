package com.example.bookstore.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The single error shape every failure returns. Clients can rely on
 * it: a machine-readable `status`, a human `message`, and — for
 * validation failures — a field->message map in `errors`.
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errors
) {
    public ApiError(int status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, null);
    }

    public ApiError(int status, String error, String message, String path, Map<String, String> errors) {
        this(LocalDateTime.now(), status, error, message, path, errors);
    }
}
