package com.example.bookstore.exception;

/**
 * Domain exception for "no such id". The service throws it; the
 * GlobalExceptionHandler maps it to HTTP 404. Throwing a domain
 * exception instead of returning null keeps the service honest and
 * makes the failure explicit in tests.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
