package com.example.bookstore.service;

import com.example.bookstore.dto.BookRequest;
import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.exception.DuplicateResourceException;
import com.example.bookstore.exception.ResourceNotFoundException;
import com.example.bookstore.mapper.BookMapper;
import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Same conventions as AuthorService: constructor injection, class-level
 * readOnly transactions with @Transactional on writes. The create/update
 * flow shows the typical service responsibilities: resolve referenced
 * entities (author must exist), enforce business rules (ISBN unique),
 * then persist — the controller never sees a repository.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;

    public Page<BookResponse> listBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(bookMapper::toResponse);
    }

    public Page<BookResponse> searchBooks(String title, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(bookMapper::toResponse);
    }

    public Page<BookResponse> listBooksByAuthor(Long authorId, Pageable pageable) {
        // Fail fast if the author does not exist, instead of returning
        // an empty page that looks like "author has no books".
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id " + authorId);
        }
        return bookRepository.findByAuthorId(authorId, pageable).map(bookMapper::toResponse);
    }

    public BookResponse getBook(Long id) {
        return bookMapper.toResponse(findBookOrThrow(id));
    }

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

    /**
     * PUT = full replace: every field in the request overwrites the
     * stored book (a missing field becomes null). For a partial update
     * you would use PATCH with a different DTO — keeping the two
     * separate is a common interview talking point.
     */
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

    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
        log.info("Deleted book id={}", id);
    }

    public Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }
}
