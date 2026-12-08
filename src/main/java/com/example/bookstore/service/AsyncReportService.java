package com.example.bookstore.service;

import com.example.bookstore.dto.DashboardResponse;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * Multithreading showcase: CompletableFuture composition + @Async.
 *
 * <p>Two patterns, both correct, and the distinction matters:
 *
 * <ul>
 *   <li><b>CompletableFuture.supplyAsync(..., taskExecutor)</b> in
 *   {@link #dashboardAsync()} — explicit, composable, and the work
 *   runs on the bounded pool from AsyncConfig. Always pass an
 *   explicit executor for blocking work: the default is the common
 *   ForkJoinPool, which is sized for CPU-bound tasks and will stall
 *   if you block its threads on I/O.</li>
 *   <li><b>@Async</b> in {@link #priceStatsAsync()} — Spring runs
 *   the method on the named executor and the returned future
 *   completes when the method returns. It only works when the method
 *   is called through the Spring proxy (from another bean, e.g. the
 *   controller). Calling an @Async method from inside the same class
 *   bypasses the proxy and runs it synchronously on the caller's
 *   thread — a classic interview trap, which is why the dashboard
 *   composition uses supplyAsync instead of self-invoking @Async
 *   methods.</li>
 * </ul>
 *
 * <p>Composition: {@code CompletableFuture.allOf(...)} waits for
 * every branch, then {@code thenApply} reads each branch with
 * {@code join()} — safe here because allOf guarantees all of them
 * are complete, so join() never blocks.
 */
@Service
@RequiredArgsConstructor
public class AsyncReportService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Qualifier("taskExecutor")
    private final Executor taskExecutor;

    /**
     * Four independent reads, run in parallel on the bounded pool,
     * then combined into one dashboard. Each branch is a cheap DB
     * read; the win is latency (one round-trip instead of four
     * sequential ones), not throughput.
     */
    public CompletableFuture<DashboardResponse> dashboardAsync() {
        CompletableFuture<Long> bookCount =
                CompletableFuture.supplyAsync(bookRepository::count, taskExecutor);
        CompletableFuture<Long> authorCount =
                CompletableFuture.supplyAsync(authorRepository::count, taskExecutor);
        CompletableFuture<BigDecimal> totalPrice =
                CompletableFuture.supplyAsync(this::totalPrice, taskExecutor);
        CompletableFuture<String> mostExpensiveTitle =
                CompletableFuture.supplyAsync(this::mostExpensiveTitle, taskExecutor);

        return CompletableFuture.allOf(bookCount, authorCount, totalPrice, mostExpensiveTitle)
                .thenApply(ignored -> new DashboardResponse(
                        bookCount.join(),
                        authorCount.join(),
                        totalPrice.join(),
                        mostExpensiveTitle.join()));
    }

    /**
     * @Async variant: called from the controller (through the proxy),
     * so Spring runs it on "taskExecutor" and the future completes
     * when the method returns. If any branch throws, the future
     * completes exceptionally — the caller handles it with
     * exceptionally()/handle() instead of blocking on get().
     */
    @Async("taskExecutor")
    public CompletableFuture<DoubleSummaryStatistics> priceStatsAsync() {
        DoubleSummaryStatistics stats = bookRepository.findAll().stream()
                .collect(Collectors.summarizingDouble(b -> b.getPrice().doubleValue()));
        return CompletableFuture.completedFuture(stats);
    }

    private BigDecimal totalPrice() {
        return bookRepository.findAll().stream()
                .map(Book::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String mostExpensiveTitle() {
        return bookRepository.findAll().stream()
                .max(Comparator.comparing(Book::getPrice))
                .map(Book::getTitle)
                .orElse("(no books)");
    }
}
