package com.example.bookstore.service.impl;

import com.example.bookstore.dto.AuthorRequest;
import com.example.bookstore.dto.AuthorResponse;
import com.example.bookstore.exception.DuplicateResourceException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.mapper.AuthorMapper;
import com.example.bookstore.model.Author;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.service.AuthorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The single implementation of {@link AuthorService}. Business logic
 * lives here, never in controllers. Constructor injection via
 * Lombok's @RequiredArgsConstructor (final fields) is the recommended
 * style: dependencies are explicit, immutable, and trivially mockable
 * in tests — field @Autowired is discouraged.
 *
 * <p>@Transactional boundaries: writes run in a transaction; reads
 * are marked readOnly so Hibernate skips dirty checking and the DB
 * can optimise. The read methods also keep the persistence context
 * open long enough for LAZY associations to resolve inside the
 * mapper.
 *
 * <p>{@code findAuthorOrThrow} is private, not on the interface: it
 * returns a JPA entity, and the interface only ever exposes DTOs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    @Override
    public Page<AuthorResponse> listAuthors(Pageable pageable) {
        return authorRepository.findAll(pageable).map(authorMapper::toResponse);
    }

    @Override
    public AuthorResponse getAuthor(Long id) {
        return authorMapper.toResponse(findAuthorOrThrow(id));
    }

    @Override
    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        if (authorRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Author with email '" + request.email() + "' already exists");
        }
        Author saved = authorRepository.save(authorMapper.toEntity(request));
        log.info("Created author id={} email={}", saved.getId(), saved.getEmail());
        return authorMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AuthorResponse updateAuthor(Long id, AuthorRequest request) {
        Author author = findAuthorOrThrow(id);
        // On email change, re-check uniqueness — but exclude self.
        if (!author.getEmail().equals(request.email()) && authorRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Author with email '" + request.email() + "' already exists");
        }
        authorMapper.updateEntity(author, request);
        // No explicit save() call: the entity is managed inside the
        // transaction, so JPA flushes the changes on commit (dirty checking).
        log.info("Updated author id={}", author.getId());
        return authorMapper.toResponse(author);
    }

    @Override
    @Transactional
    public void deleteAuthor(Long id) {
        Author author = findAuthorOrThrow(id);
        authorRepository.delete(author);
        log.info("Deleted author id={}", id);
    }

    /** Shared lookup — one place that decides what "not found" means. */
    private Author findAuthorOrThrow(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + id));
    }
}
