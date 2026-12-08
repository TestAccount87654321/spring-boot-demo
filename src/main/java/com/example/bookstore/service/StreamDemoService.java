package com.example.bookstore.service;

import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.mapper.BookMapper;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * A showcase of the Stream API operations EPAM interviews test most.
 * Every method is one pipeline over the same data (all books), so you
 * can read each pipeline top to bottom and see exactly which
 * intermediate / terminal operation does what.
 *
 * <p>All reads run inside a read-only transaction so the LAZY author
 * association can be touched safely — without it, touching
 * {@code book.getAuthor()} outside a transaction throws
 * LazyInitializationException. That is also why the mapper's
 * {@code toResponse} is only ever called from inside a service method.
 *
 * <p>Interview note: a stream pipeline is lazy — nothing runs until a
 * terminal operation (collect, findFirst, count, reduce, ...) is hit.
 * Intermediate operations (filter, map, sorted, distinct, limit, skip,
 * flatMap) only describe the work; the terminal operation triggers it.
 * Short-circuiting terminals (findFirst, anyMatch, allMatch, limit)
 * can stop the pipeline early.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StreamDemoService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    private List<Book> allBooks() {
        return bookRepository.findAll();
    }

    /** filter + map: titles of books priced above the given amount. */
    public List<String> titlesAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .filter(b -> b.getPrice().compareTo(minPrice) > 0)
                .map(Book::getTitle)
                .toList();
    }

    /** map: every title, in database order. */
    public List<String> allTitles() {
        return allBooks().stream()
                .map(Book::getTitle)
                .toList();
    }

    /** sorted: books ordered by price, ascending or descending. */
    public List<BookResponse> booksSortedByPrice(boolean descending) {
        Comparator<Book> byPrice = Comparator.comparing(Book::getPrice);
        if (descending) {
            byPrice = byPrice.reversed();
        }
        return allBooks().stream()
                .sorted(byPrice)
                .map(bookMapper::toResponse)
                .toList();
    }

    /** groupingBy + mapping: author name -> titles of their books. */
    public Map<String, List<String>> titlesGroupedByAuthor() {
        return allBooks().stream()
                .collect(Collectors.groupingBy(
                        b -> b.getAuthor().getName(),
                        Collectors.mapping(Book::getTitle, Collectors.toList())));
    }

    /** groupingBy + counting: author name -> number of books. */
    public Map<String, Long> bookCountByAuthor() {
        return allBooks().stream()
                .collect(Collectors.groupingBy(
                        b -> b.getAuthor().getName(),
                        Collectors.counting()));
    }

    /** max: the most expensive book (maxBy as a terminal operation). */
    public Optional<BookResponse> mostExpensiveBook() {
        return allBooks().stream()
                .max(Comparator.comparing(Book::getPrice))
                .map(bookMapper::toResponse);
    }

    /** min: the cheapest book. */
    public Optional<BookResponse> cheapestBook() {
        return allBooks().stream()
                .min(Comparator.comparing(Book::getPrice))
                .map(bookMapper::toResponse);
    }

    /**
     * sorted + skip + findFirst: the second most expensive book.
     * This is the "second largest element" interview question, applied
     * to books — sort descending, skip one, take the next. (On raw
     * numbers you would add distinct() first so a duplicated maximum
     * does not come back as the "second" largest.)
     */
    public Optional<BookResponse> secondMostExpensiveBook() {
        return allBooks().stream()
                .sorted(Comparator.comparing(Book::getPrice).reversed())
                .skip(1)
                .findFirst()
                .map(bookMapper::toResponse);
    }

    /** map + reduce: total price of all books. */
    public BigDecimal totalPrice() {
        return allBooks().stream()
                .map(Book::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** summarizingDouble: count, sum, min, average and max in one pass. */
    public DoubleSummaryStatistics priceStats() {
        return allBooks().stream()
                .collect(Collectors.summarizingDouble(b -> b.getPrice().doubleValue()));
    }

    /** map + joining: all titles as one comma-separated string. */
    public String titlesJoined() {
        return allBooks().stream()
                .map(Book::getTitle)
                .collect(Collectors.joining(", "));
    }

    /** partitioningBy: books split into two groups by a price threshold. */
    public Map<Boolean, List<BookResponse>> booksPartitionedByPrice(BigDecimal threshold) {
        return allBooks().stream()
                .collect(Collectors.partitioningBy(
                        b -> b.getPrice().compareTo(threshold) > 0,
                        Collectors.mapping(bookMapper::toResponse, Collectors.toList())));
    }

    /** map + distinct: every author name, once. */
    public List<String> distinctAuthorNames() {
        return allBooks().stream()
                .map(b -> b.getAuthor().getName())
                .distinct()
                .toList();
    }

    /** anyMatch: short-circuits on the first match. */
    public boolean anyBookAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .anyMatch(b -> b.getPrice().compareTo(minPrice) > 0);
    }

    /** allMatch: short-circuits on the first non-match. */
    public boolean allBooksAbovePrice(BigDecimal minPrice) {
        return allBooks().stream()
                .allMatch(b -> b.getPrice().compareTo(minPrice) > 0);
    }

    /** filter + findFirst: first book whose title starts with the prefix. */
    public Optional<BookResponse> firstBookWithTitlePrefix(String prefix) {
        return allBooks().stream()
                .filter(b -> b.getTitle().startsWith(prefix))
                .findFirst()
                .map(bookMapper::toResponse);
    }

    /**
     * flatMap: every word in every title, lower-cased, distinct, sorted.
     * map would give Stream&lt;String[]&gt; (one array per title);
     * flatMap flattens those arrays into a single Stream&lt;String&gt;.
     */
    public List<String> distinctWordsInTitles() {
        return allBooks().stream()
                .map(Book::getTitle)
                .flatMap(title -> Arrays.stream(title.split("\\s+")))
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }

    /** sorted + limit: the N most expensive books. */
    public List<BookResponse> topNMostExpensive(int n) {
        return allBooks().stream()
                .sorted(Comparator.comparing(Book::getPrice).reversed())
                .limit(n)
                .map(bookMapper::toResponse)
                .toList();
    }

    /**
     * parallelStream: the same word pipeline as distinctWordsInTitles,
     * split across the common ForkJoinPool. Same result, different
     * execution — and that is the interview point:
     *
     * <p>Use parallel streams only for large, CPU-bound, splittable
     * workloads (big in-memory lists, pure computation). They HURT
     * when the data is small (thread overhead dominates — with 3
     * books this is slower, not faster), when the work blocks on I/O
     * (it starves the shared common pool), when order matters and
     * the pipeline is stateful, or when the source is a JPA lazy
     * collection. Measure before and after; never parallelise on
     * principle.
     */
    public List<String> distinctWordsInTitlesParallel() {
        return allBooks().stream()
                .parallel()
                .map(Book::getTitle)
                .flatMap(title -> Arrays.stream(title.split("\\s+")))
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .toList();
    }
}
