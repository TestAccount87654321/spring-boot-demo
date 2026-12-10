package com.example.bookstore.service.impl;

import com.example.bookstore.dto.DashboardResponse;
import com.example.bookstore.model.Book;
import com.example.bookstore.repository.AuthorRepository;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.AsyncReportService;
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
 * The single implementation of {@link AsyncReportService}.
 * Multithreading showcase: CompletableFuture composition + @Async.
 * See the interface for the two patterns and why they differ.
 */
@Service
@RequiredArgsConstructor
public class AsyncReportServiceImpl implements AsyncReportService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Qualifier("taskExecutor")
    private final Executor taskExecutor;

    @Override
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

    @Override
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
