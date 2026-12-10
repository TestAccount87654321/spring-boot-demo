package com.example.bookstore.service.impl;

import com.example.bookstore.dto.BookRequest;
import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.exception.DuplicateResourceException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.mapper.BookMapper;
import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The single implementation of {@link BookService}. Same conventions
 * as AuthorServiceImpl: constructor injection, class-level readOnly
 * transactions with @Transactional on writes. The create/update flow
 * shows the typical service responsibilities: resolve referenced
 * entities (author must exist), enforce business rules (ISBN unique),
 * then persist — the controller never sees a repository.
 *
 * <p>{@code findBookOrThrow} is deliberately private, not on the
 * interface: it returns a JPA entity, and the interface is the
 * boundary that only ever exposes DTOs. Callers get a 404 through
 * the public methods; they never need the entity itself.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;

    @Override
    public Page<BookResponse> listBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(bookMapper::toResponse);
    }

    @Override
    public Page<BookResponse> searchBooks(String title, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(bookMapper::toResponse);
    }

    @Override
    public Page<BookResponse> listBooksByAuthor(Long authorId, Pageable pageable) {
        // Fail fast if the author does not exist, instead of returning
        // an empty page that looks like "author has no books".
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id " + authorId);
        }
        return bookRepository.findByAuthorId(authorId, pageable).map(bookMapper::toResponse);
    }

    @Override
    public BookResponse getBook(Long id) {
        return bookMapper.toResponse(findBookOrThrow(id));
    }

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("Book with ISBN '" + request.isbn() + "' already exists");
        }
        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + request.authorId()));
        Book saved = bookRepository.save(bookMapper.toEntity(request, author));
        log.info("Created book id={} isbn={}", saved.getId(), saved.getIsbn());
        return bookMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findBookOrThrow(id);
        if (!book.getIsbn().equals(request.isbn()) && bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("Book with ISBN '" + request.isbn() + "' already exists");
        }
        Author author = authorRepository.findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id " + request.authorId()));
        bookMapper.updateEntity(book, request, author);
        log.info("Updated book id={}", book.getId());
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
        log.info("Deleted book id={}", id);
    }

    /** Shared lookup — one place that decides what "not found" means. */
    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }
}
