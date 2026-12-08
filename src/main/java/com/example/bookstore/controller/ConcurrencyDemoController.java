package com.example.bookstore.controller;

import com.example.bookstore.dto.DashboardResponse;
import com.example.bookstore.service.AsyncReportService;
import com.example.bookstore.service.BookViewCounter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.DoubleSummaryStatistics;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Endpoints for the multithreading demos. The async endpoints return
 * CompletableFuture — Spring MVC handles that natively (Servlet async):
 * the request thread is released while the work runs on the
 * "taskExecutor" pool, and the response is written when the future
 * completes. That is the non-blocking shape interviewers want to see.
 */
@Slf4j
@RestController
@RequestMapping("/api/concurrency")
@RequiredArgsConstructor
public class ConcurrencyDemoController {

    private final AsyncReportService asyncReportService;
    private final BookViewCounter bookViewCounter;

    /** Four independent reads run in parallel, combined into one response. */
    @GetMapping("/dashboard")
    public CompletableFuture<ResponseEntity<DashboardResponse>> dashboard() {
        return asyncReportService.dashboardAsync()
                .thenApply(ResponseEntity::ok);
    }

    /** @Async price statistics, computed on the bounded pool. */
    @GetMapping("/price-stats")
    public CompletableFuture<ResponseEntity<DoubleSummaryStatistics>> priceStats() {
        return asyncReportService.priceStatsAsync()
                .thenApply(ResponseEntity::ok);
    }

    /** Thread-safe view counter: increment and return the new count. */
    @PostMapping("/books/{id}/view")
    public ResponseEntity<Long> recordView(@PathVariable Long id) {
        return ResponseEntity.ok(bookViewCounter.incrementAndGet(id));
    }

    /** Current view count for one book (0 if never viewed). */
    @GetMapping("/books/{id}/views")
    public ResponseEntity<Long> views(@PathVariable Long id) {
        return ResponseEntity.ok(bookViewCounter.getViews(id));
    }

    /** Snapshot of all view counts. */
    @GetMapping("/books/views")
    public ResponseEntity<Map<Long, Long>> allViews() {
        return ResponseEntity.ok(bookViewCounter.snapshot());
    }
}
