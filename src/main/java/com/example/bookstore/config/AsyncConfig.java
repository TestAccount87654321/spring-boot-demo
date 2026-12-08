package com.example.bookstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Best practice: never rely on Spring's default async executor.
 * The default (SimpleAsyncTaskExecutor) creates a brand-new thread
 * for every task, has no queue and no bound — under load it will
 * exhaust the machine. This pool is bounded, named (so threads show
 * up clearly in logs and thread dumps), and shuts down gracefully.
 *
 * <p>A bean named "taskExecutor" is what Spring's @Async support
 * picks up by default; @Async methods below name it explicitly
 * anyway, so the wiring is visible.
 *
 * <p>Interview note: the numbers are a starting point, not magic.
 * Core = CPU count, max = 2x CPU, queue = 100. For I/O-bound work
 * you size larger; for CPU-bound work you size at CPU count. Always
 * be able to explain why you chose the numbers.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int cores = Runtime.getRuntime().availableProcessors();
        executor.setCorePoolSize(cores);
        executor.setMaxPoolSize(cores * 2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("bookstore-async-");
        // When the queue is full, run the task on the caller's thread
        // (backpressure) instead of dropping it or throwing
        // RejectedExecutionException. The caller slows down, the work
        // is never lost.
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // Graceful shutdown: finish in-flight tasks, wait up to 30s.
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}
