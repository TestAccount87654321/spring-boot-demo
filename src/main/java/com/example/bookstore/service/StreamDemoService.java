package com.example.bookstore.service;

import com.example.bookstore.dto.BookResponse;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contract for the Stream API showcase — see {@link BookService}
 * for why the service layer is split into interface + Impl. The
 * single implementation is
 * {@code com.example.bookstore.service.impl.StreamDemoServiceImpl}.
 *
 * <p>Every method is one pipeline over the same data (all books),
 * so you can read each pipeline top to bottom and see exactly which
 * intermediate / terminal operation does what.
 *
 * <p>Interview note: a stream pipeline is lazy — nothing runs until
 * a terminal operation (collect, findFirst, count, reduce, ...) is
 * hit. Intermediate operations (filter, map, sorted, distinct,
 * limit, skip, flatMap) only describe the work; the terminal
 * operation triggers it. Short-circuiting terminals (findFirst,
 * anyMatch, allMatch, limit) can stop the pipeline early.
 */
public interface StreamDemoService {

    /** filter + map: titles of books priced above the given amount. */
    List<String> titlesAbovePrice(BigDecimal minPrice);

    /** map: every title, in database order. */
    List<String> allTitles();

    /** sorted: books ordered by price, ascending or descending. */
    List<BookResponse> booksSortedByPrice(boolean descending);

    /** groupingBy + mapping: author name -> titles of their books. */
    Map<String, List<String>> titlesGroupedByAuthor();

    /** groupingBy + counting: author name -> number of books. */
    Map<String, Long> bookCountByAuthor();

    /** max: the most expensive book (maxBy as a terminal operation). */
    Optional<BookResponse> mostExpensiveBook();

    /** min: the cheapest book. */
    Optional<BookResponse> cheapestBook();

    /**
     * sorted + skip + findFirst: the second most expensive book.
     * This is the "second largest element" interview question, applied
     * to books — sort descending, skip one, take the next. (On raw
     * numbers you would add distinct() first so a duplicated maximum
     * does not come back as the "second" largest.)
     */
    Optional<BookResponse> secondMostExpensiveBook();

    /** map + reduce: total price of all books. */
    BigDecimal totalPrice();

    /** summarizingDouble: count, sum, min, average and max in one pass. */
    DoubleSummaryStatistics priceStats();

    /** map + joining: all titles as one comma-separated string. */
    String titlesJoined();

    /** partitioningBy: books split into two groups by a price threshold. */
    Map<Boolean, List<BookResponse>> booksPartitionedByPrice(BigDecimal threshold);

    /** map + distinct: every author name, once. */
    List<String> distinctAuthorNames();

    /** anyMatch: short-circuits on the first match. */
    boolean anyBookAbovePrice(BigDecimal minPrice);

    /** allMatch: short-circuits on the first non-match. */
    boolean allBooksAbovePrice(BigDecimal minPrice);

    /** filter + findFirst: first book whose title starts with the prefix. */
    Optional<BookResponse> firstBookWithTitlePrefix(String prefix);

    /**
     * flatMap: every word in every title, lower-cased, distinct, sorted.
     * map would give Stream&lt;String[]&gt; (one array per title);
     * flatMap flattens those arrays into a single Stream&lt;String&gt;.
     */
    List<String> distinctWordsInTitles();

    /** sorted + limit: the N most expensive books. */
    List<BookResponse> topNMostExpensive(int n);

    /**
     * parallelStream: the same word pipeline as
     * {@link #distinctWordsInTitles()}, split across the common
     * ForkJoinPool. Same result, different execution — and that is
     * the interview point: use parallel streams only for large,
     * CPU-bound, splittable workloads (big in-memory lists, pure
     * computation). They HURT when the data is small (thread overhead
     * dominates — with 3 books this is slower, not faster), when the
     * work blocks on I/O (it starves the shared common pool), when
     * order matters and the pipeline is stateful, or when the source
     * is a JPA lazy collection. Measure before and after; never
     * parallelise on principle.
     */
    List<String> distinctWordsInTitlesParallel();
}
