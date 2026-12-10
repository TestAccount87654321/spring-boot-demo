package com.example.bookstore.service;

import com.example.bookstore.dto.AuthorRequest;
import com.example.bookstore.dto.AuthorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Contract for author business logic — see {@link BookService} for
 * why the service layer is split into interface + Impl. The single
 * implementation is
 * {@code com.example.bookstore.service.impl.AuthorServiceImpl}.
 *
 * <p>Rules the implementation enforces: author emails are unique,
 * and a missing author is a 404 (ResourceNotFoundException).
 */
public interface AuthorService {

    Page<AuthorResponse> listAuthors(Pageable pageable);

    AuthorResponse getAuthor(Long id);

    AuthorResponse createAuthor(AuthorRequest request);

    AuthorResponse updateAuthor(Long id, AuthorRequest request);

    void deleteAuthor(Long id);
}
