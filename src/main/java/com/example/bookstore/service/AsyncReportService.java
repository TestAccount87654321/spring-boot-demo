package com.example.bookstore.service;

import com.example.bookstore.dto.DashboardResponse;

import java.util.DoubleSummaryStatistics;
import java.util.concurrent.CompletableFuture;

/**
 * Contract for the multithreading showcase — see
 * {@link BookService} for why the service layer is split into
 * interface + Impl. The single implementation is
 * {@code com.example.bookstore.service.impl.AsyncReportServiceImpl}.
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
public interface AsyncReportService {

    /**
     * Four independent reads, run in parallel on the bounded pool,
     * then combined into one dashboard. Each branch is a cheap DB
     * read; the win is latency (one round-trip instead of four
     * sequential ones), not throughput.
     */
    CompletableFuture<DashboardResponse> dashboardAsync();

    /**
     * @Async variant: called from the controller (through the proxy),
     * so Spring runs it on "taskExecutor" and the future completes
     * when the method returns. If any branch throws, the future
     * completes exceptionally — the caller handles it with
     * exceptionally()/handle() instead of blocking on get().
     */
    CompletableFuture<DoubleSummaryStatistics> priceStatsAsync();
}
