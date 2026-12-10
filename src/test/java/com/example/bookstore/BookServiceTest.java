package com.example.bookstore;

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
import com.example.bookstore.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Plain unit test: no Spring context, just Mockito. The service is
 * tested in isolation with its collaborators mocked — this is the
 * fastest layer of the test pyramid and the one interviewers most
 * often ask about ("how do you test a service?").
 */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    // Real mapper: it has no dependencies, so there is nothing to mock.
    private final BookMapper bookMapper = new BookMapper();

    private BookService bookService;

    private Author author;

    @BeforeEach
    void setUp() {
        bookService = new BookServiceImpl(bookRepository, authorRepository, bookMapper);
        author = Author.builder().id(1L).name("Robert C. Martin").email("uncle.bob@example.com").build();
    }

    @Test
    void createBook_success() {
        BookRequest request = new BookRequest(
                "Clean Code", "9780132350884", new BigDecimal("42.99"),
                LocalDate.of(2008, 8, 1), 1L);

        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));
        // Return the entity that was passed in, with an id as if persisted.
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book book = invocation.getArgument(0);
            book.setId(10L);
            return book;
        });

        BookResponse response = bookService.createBook(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Clean Code");
        assertThat(response.authorId()).isEqualTo(1L);
        assertThat(response.authorName()).isEqualTo("Robert C. Martin");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_duplicateIsbn_throws() {
        BookRequest request = new BookRequest(
                "Clean Code", "9780132350884", new BigDecimal("42.99"),
                LocalDate.of(2008, 8, 1), 1L);

        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("9780132350884");

        // The author must never be looked up and nothing saved —
        // the duplicate check fails fast, before any other work.
        verify(authorRepository, never()).findById(any());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void createBook_unknownAuthor_throws() {
        BookRequest request = new BookRequest(
                "Clean Code", "9780132350884", new BigDecimal("42.99"),
                LocalDate.of(2008, 8, 1), 99L);

        when(bookRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.createBook(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getBook_notFound_throws() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBook(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
