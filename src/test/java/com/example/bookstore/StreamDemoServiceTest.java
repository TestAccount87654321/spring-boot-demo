package com.example.bookstore;

import com.example.bookstore.mapper.BookMapper;
import com.example.bookstore.model.Author;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.StreamDemoService;
import com.example.bookstore.service.impl.StreamDemoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the Stream demo pipelines. Same pattern as
 * BookServiceTest: the repository is mocked, the mapper is real.
 * The data mirrors the seed data (data.sql) so the expected values
 * are the same ones the live endpoints return.
 */
@ExtendWith(MockitoExtension.class)
class StreamDemoServiceTest {

    @Mock
    private BookRepository bookRepository;

    private final BookMapper bookMapper = new BookMapper();

    private StreamDemoService streamDemoService;

    @BeforeEach
    void setUp() {
        streamDemoService = new StreamDemoServiceImpl(bookRepository, bookMapper);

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
    }

    @Test
    void titlesAbovePrice_filtersAndMaps() {
        assertThat(streamDemoService.titlesAbovePrice(new BigDecimal("40")))
                .containsExactly("Clean Code", "Effective Java");
    }

    @Test
    void booksSortedByPrice_descending() {
        assertThat(streamDemoService.booksSortedByPrice(true))
                .extracting(b -> b.title())
                .containsExactly("Effective Java", "Clean Code", "Clean Architecture");
    }

    @Test
    void titlesGroupedByAuthor_groupsTitles() {
        assertThat(streamDemoService.titlesGroupedByAuthor())
                .isEqualTo(Map.of(
                        "Robert C. Martin", List.of("Clean Code", "Clean Architecture"),
                        "Joshua Bloch", List.of("Effective Java")));
    }

    @Test
    void bookCountByAuthor_counts() {
        assertThat(streamDemoService.bookCountByAuthor())
                .isEqualTo(Map.of("Robert C. Martin", 2L, "Joshua Bloch", 1L));
    }

    @Test
    void mostExpensiveBook_isEffectiveJava() {
        assertThat(streamDemoService.mostExpensiveBook())
                .isPresent()
                .get()
                .extracting(b -> b.title())
                .isEqualTo("Effective Java");
    }

    @Test
    void secondMostExpensiveBook_isCleanCode() {
        // The "second largest" pattern: sort descending, skip one, take the next.
        assertThat(streamDemoService.secondMostExpensiveBook())
                .isPresent()
                .get()
                .extracting(b -> b.title())
                .isEqualTo("Clean Code");
    }

    @Test
    void totalPrice_sumsAllPrices() {
        assertThat(streamDemoService.totalPrice())
                .isEqualByComparingTo(new BigDecimal("132.97"));
    }

    @Test
    void priceStats_countsAndAverages() {
        DoubleSummaryStatistics stats = streamDemoService.priceStats();
        assertThat(stats.getCount()).isEqualTo(3);
        assertThat(stats.getSum()).isEqualTo(132.97);
        assertThat(stats.getMin()).isEqualTo(39.99);
        assertThat(stats.getMax()).isEqualTo(49.99);
        assertThat(stats.getAverage()).isEqualTo(132.97 / 3);
    }

    @Test
    void titlesJoined_joinsWithComma() {
        assertThat(streamDemoService.titlesJoined())
                .isEqualTo("Clean Code, Clean Architecture, Effective Java");
    }

    @Test
    void booksPartitionedByPrice_splitsAtThreshold() {
        Map<Boolean, List<?>> partitioned =
                streamDemoService.booksPartitionedByPrice(new BigDecimal("40"));
        assertThat(partitioned.get(true)).hasSize(2); // 42.99, 49.99
        assertThat(partitioned.get(false)).hasSize(1); // 39.99
    }

    @Test
    void distinctAuthorNames_deduplicates() {
        assertThat(streamDemoService.distinctAuthorNames())
                .containsExactly("Robert C. Martin", "Joshua Bloch");
    }

    @Test
    void anyAndAllMatch_shortCircuit() {
        assertThat(streamDemoService.anyBookAbovePrice(new BigDecimal("45"))).isTrue();
        assertThat(streamDemoService.anyBookAbovePrice(new BigDecimal("50"))).isFalse();
        assertThat(streamDemoService.allBooksAbovePrice(new BigDecimal("30"))).isTrue();
        assertThat(streamDemoService.allBooksAbovePrice(new BigDecimal("40"))).isFalse();
    }

    @Test
    void firstBookWithTitlePrefix_findsFirst() {
        assertThat(streamDemoService.firstBookWithTitlePrefix("Clean"))
                .isPresent()
                .get()
                .extracting(b -> b.title())
                .isEqualTo("Clean Code");
        assertThat(streamDemoService.firstBookWithTitlePrefix("Z")).isEmpty();
    }

    @Test
    void distinctWordsInTitles_flatMapsTitles() {
        assertThat(streamDemoService.distinctWordsInTitles())
                .containsExactly("architecture", "clean", "code", "effective", "java");
    }

    @Test
    void topNMostExpensive_limits() {
        assertThat(streamDemoService.topNMostExpensive(2))
                .extracting(b -> b.title())
                .containsExactly("Effective Java", "Clean Code");
    }

    @Test
    void distinctWordsInTitlesParallel_matchesSequential() {
        // Same result as the sequential pipeline — parallel changes
        // execution, not the outcome.
        assertThat(streamDemoService.distinctWordsInTitlesParallel())
                .containsExactly("architecture", "clean", "code", "effective", "java");
    }
}
