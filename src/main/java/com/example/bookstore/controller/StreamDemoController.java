package com.example.bookstore.controller;

import com.example.bookstore.dto.BookResponse;
import com.example.bookstore.service.StreamDemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Read-only demo endpoints for the Stream API operations EPAM
 * interviews test most. Every endpoint maps to one pipeline in
 * {@link StreamDemoService} — hit them with curl, read the JSON,
 * then open the service and trace the pipeline that produced it.
 * All endpoints are GETs over the seeded books, so they are safe to
 * call repeatedly while revising.
 *
 * <p>Seed data: Clean Code 42.99, Clean Architecture 39.99
 * (both Robert C. Martin), Effective Java 49.99 (Joshua Bloch).
 */
@Slf4j
@RestController
@RequestMapping("/api/streams")
@RequiredArgsConstructor
public class StreamDemoController {

    private final StreamDemoService streamDemoService;

    /** filter + map: titles of books priced above minPrice. */
    @GetMapping("/books/expensive")
    public ResponseEntity<List<String>> titlesAbovePrice(
            @RequestParam(defaultValue = "40") BigDecimal minPrice) {
        return ResponseEntity.ok(streamDemoService.titlesAbovePrice(minPrice));
    }

    /** map: every title. */
    @GetMapping("/books/titles")
    public ResponseEntity<List<String>> allTitles() {
        return ResponseEntity.ok(streamDemoService.allTitles());
    }

    /** sorted: books ordered by price. */
    @GetMapping("/books/sorted-by-price")
    public ResponseEntity<List<BookResponse>> booksSortedByPrice(
            @RequestParam(defaultValue = "false") boolean descending) {
        return ResponseEntity.ok(streamDemoService.booksSortedByPrice(descending));
    }

    /** groupingBy + mapping: author name -> their book titles. */
    @GetMapping("/books/grouped-by-author")
    public ResponseEntity<Map<String, List<String>>> titlesGroupedByAuthor() {
        return ResponseEntity.ok(streamDemoService.titlesGroupedByAuthor());
    }

    /** groupingBy + counting: author name -> number of books. */
    @GetMapping("/books/count-by-author")
    public ResponseEntity<Map<String, Long>> bookCountByAuthor() {
        return ResponseEntity.ok(streamDemoService.bookCountByAuthor());
    }

    /** max: the most expensive book. */
    @GetMapping("/books/most-expensive")
    public ResponseEntity<BookResponse> mostExpensiveBook() {
        return streamDemoService.mostExpensiveBook()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** min: the cheapest book. */
    @GetMapping("/books/cheapest")
    public ResponseEntity<BookResponse> cheapestBook() {
        return streamDemoService.cheapestBook()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** sorted + skip + findFirst: the second most expensive book. */
    @GetMapping("/books/second-most-expensive")
    public ResponseEntity<BookResponse> secondMostExpensiveBook() {
        return streamDemoService.secondMostExpensiveBook()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** map + reduce: total price of all books. */
    @GetMapping("/books/total-price")
    public ResponseEntity<BigDecimal> totalPrice() {
        return ResponseEntity.ok(streamDemoService.totalPrice());
    }

    /** summarizingDouble: count, sum, min, average, max in one pass. */
    @GetMapping("/books/price-stats")
    public ResponseEntity<DoubleSummaryStatistics> priceStats() {
        return ResponseEntity.ok(streamDemoService.priceStats());
    }

    /** map + joining: all titles as one comma-separated string. */
    @GetMapping("/books/titles-joined")
    public ResponseEntity<String> titlesJoined() {
        return ResponseEntity.ok(streamDemoService.titlesJoined());
    }

    /** partitioningBy: books split by a price threshold. */
    @GetMapping("/books/partitioned")
    public ResponseEntity<Map<Boolean, List<BookResponse>>> booksPartitionedByPrice(
            @RequestParam(defaultValue = "40") BigDecimal threshold) {
        return ResponseEntity.ok(streamDemoService.booksPartitionedByPrice(threshold));
    }

    /** map + distinct: every author name, once. */
    @GetMapping("/books/distinct-authors")
    public ResponseEntity<List<String>> distinctAuthorNames() {
        return ResponseEntity.ok(streamDemoService.distinctAuthorNames());
    }

    /** anyMatch: is any book priced above minPrice? */
    @GetMapping("/books/any-expensive")
    public ResponseEntity<Boolean> anyBookAbovePrice(
            @RequestParam(defaultValue = "45") BigDecimal minPrice) {
        return ResponseEntity.ok(streamDemoService.anyBookAbovePrice(minPrice));
    }

    /** allMatch: are all books priced above minPrice? */
    @GetMapping("/books/all-expensive")
    public ResponseEntity<Boolean> allBooksAbovePrice(
            @RequestParam(defaultValue = "30") BigDecimal minPrice) {
        return ResponseEntity.ok(streamDemoService.allBooksAbovePrice(minPrice));
    }

    /** filter + findFirst: first book whose title starts with the prefix. */
    @GetMapping("/books/first-by-title")
    public ResponseEntity<BookResponse> firstBookWithTitlePrefix(
            @RequestParam(defaultValue = "C") String prefix) {
        return streamDemoService.firstBookWithTitlePrefix(prefix)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** flatMap: every word in every title, distinct and sorted. */
    @GetMapping("/books/words")
    public ResponseEntity<List<String>> distinctWordsInTitles() {
        return ResponseEntity.ok(streamDemoService.distinctWordsInTitles());
    }

    /** sorted + limit: the N most expensive books. */
    @GetMapping("/books/top")
    public ResponseEntity<List<BookResponse>> topNMostExpensive(
            @RequestParam(defaultValue = "2") int n) {
        return ResponseEntity.ok(streamDemoService.topNMostExpensive(n));
    }

    /** parallelStream: same word pipeline as /books/words, run in parallel. */
    @GetMapping("/books/words-parallel")
    public ResponseEntity<List<String>> distinctWordsInTitlesParallel() {
        return ResponseEntity.ok(streamDemoService.distinctWordsInTitlesParallel());
    }
}
