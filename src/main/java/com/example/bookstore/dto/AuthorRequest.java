package com.example.bookstore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Inbound DTO. Records are ideal here: immutable, concise, and the
 * validation annotations sit on the components so @Valid in the
 * controller triggers them before the service ever runs.
 */
public record AuthorRequest(

        @NotBlank(message = "name must not be blank")
        @Size(max = 200, message = "name must be at most 200 characters")
        String name,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        String email,

        @Size(max = 2000, message = "bio must be at most 2000 characters")
        String bio
) {
}
