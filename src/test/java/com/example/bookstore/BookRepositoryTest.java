package com.example.bookstore;

import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Data slice test: real JPA against the embedded H2, with the seed
 * data from data.sql loaded. This is where derived query methods are
 * proven — the method name is the query, so a typo here fails loudly.
 * No mocks: the repository talks to a real (in-memory) database.
 */
@DataJpaTest
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void existsByIsbn_seededBook_returnsTrue() {
        assertThat(bookRepository.existsByIsbn("9780132350884")).isTrue();
        assertThat(bookRepository.existsByIsbn("0000000000000")).isFalse();
    }

    @Test
    void findByTitleContainingIgnoreCase_matchesCaseInsensitively() {
        Page<Book> clean = bookRepository.findByTitleContainingIgnoreCase("CLEAN", PageRequest.of(0, 10));
        assertThat(clean.getTotalElements()).isEqualTo(2);
        assertThat(clean.getContent())
                .extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Clean Code", "Clean Architecture");

        Page<Book> effective = bookRepository.findByTitleContainingIgnoreCase("effective", PageRequest.of(0, 10));
        assertThat(effective.getTotalElements()).isEqualTo(1);

        Page<Book> none = bookRepository.findByTitleContainingIgnoreCase("does-not-exist", PageRequest.of(0, 10));
        assertThat(none.getTotalElements()).isZero();
    }

    @Test
    void findByAuthorId_returnsOnlyThatAuthorsBooks() {
        Page<Book> author1 = bookRepository.findByAuthorId(1L, PageRequest.of(0, 10));
        assertThat(author1.getTotalElements()).isEqualTo(2);

        Page<Book> author2 = bookRepository.findByAuthorId(2L, PageRequest.of(0, 10));
        assertThat(author2.getTotalElements()).isEqualTo(1);
        assertThat(author2.getContent().get(0).getTitle()).isEqualTo("Effective Java");
    }
}
