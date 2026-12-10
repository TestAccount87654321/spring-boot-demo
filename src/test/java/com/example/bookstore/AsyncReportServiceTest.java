package com.example.bookstore;

import com.example.bookstore.dto.DashboardResponse;
import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.AsyncReportService;
import com.example.bookstore.service.impl.AsyncReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the async composition. The executor is
 * Runnable::run — synchronous — so the futures complete inline and
 * the test stays deterministic. What is under test is the
 * composition (allOf + join), not the threading; thread behaviour
 * is covered by the pool configuration, not by assertions.
 * (The @Async annotation on priceStatsAsync is inert without a
 * Spring proxy, so that method also runs inline here.)
 */
@ExtendWith(MockitoExtension.class)
class AsyncReportServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    private AsyncReportService asyncReportService;

    @BeforeEach
    void setUp() {
        // Synchronous executor: supplyAsync runs on the calling thread.
        asyncReportService = new AsyncReportServiceImpl(bookRepository, authorRepository, Runnable::run);

        Author martin = Author.builder().id(1L).name("Robert C. Martin").email("uncle.bob@example.com").build();
        Author bloch = Author.builder().id(2L).name("Joshua Bloch").email("joshua.bloch@example.com").build();

        List<Book> books = List.of(
                Book.builder().id(1L).title("Clean Code").isbn("9780132350884")
                        .price(new BigDecimal("42.99")).author(martin).build(),
                Book.builder().id(2L).title("Clean Architecture").isbn("9780134494166")
                        .price(new BigDecimal("39.99")).author(martin).build(),
                Book.builder().id(3L).title("Effective Java").isbn("9780134685991")
                        .price(new BigDecimal("49.99")).author(bloch).build()
        );

        when(bookRepository.findAll()).thenReturn(books);
        when(bookRepository.count()).thenReturn(3L);
        when(authorRepository.count()).thenReturn(2L);
    }

    @Test
    void dashboardAsync_combinesAllBranches() {
        DashboardResponse dashboard = asyncReportService.dashboardAsync().join();

        assertThat(dashboard.bookCount()).isEqualTo(3);
        assertThat(dashboard.authorCount()).isEqualTo(2);
        assertThat(dashboard.totalPrice()).isEqualByComparingTo(new BigDecimal("132.97"));
        assertThat(dashboard.mostExpensiveTitle()).isEqualTo("Effective Java");
    }

    @Test
    void priceStatsAsync_returnsSummary() {
        DoubleSummaryStatistics stats = asyncReportService.priceStatsAsync().join();

        assertThat(stats.getCount()).isEqualTo(3);
        assertThat(stats.getSum()).isEqualTo(132.97);
        assertThat(stats.getMin()).isEqualTo(39.99);
        assertThat(stats.getMax()).isEqualTo(49.99);
    }
}
