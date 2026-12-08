package com.example.bookstore;

import com.example.bookstore.service.BookViewCounter;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the counter is actually thread-safe: 10 threads x 1,000
 * increments must land exactly at 10,000. With a plain HashMap +
 * long (or a non-atomic increment) this test fails with lost updates.
 */
class BookViewCounterTest {

    @Test
    void singleThreaded_counts() {
        BookViewCounter counter = new BookViewCounter();

        assertThat(counter.getViews(1L)).isEqualTo(0);
        assertThat(counter.incrementAndGet(1L)).isEqualTo(1);
        assertThat(counter.incrementAndGet(1L)).isEqualTo(2);
        assertThat(counter.getViews(1L)).isEqualTo(2);
        assertThat(counter.getViews(99L)).isEqualTo(0);
        assertThat(counter.snapshot()).containsEntry(1L, 2L);
    }

    @Test
    void concurrentIncrements_noLostUpdates() throws InterruptedException {
        BookViewCounter counter = new BookViewCounter();
        int threads = 10;
        int incrementsPerThread = 1_000;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1); // release all threads at once
        CountDownLatch done = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                try {
                    start.await(); // wait for the gun
                    for (int i = 0; i < incrementsPerThread; i++) {
                        counter.incrementAndGet(1L);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown(); // fire
        assertThat(done.await(10, TimeUnit.SECONDS)).isTrue();
        pool.shutdown();

        assertThat(counter.getViews(1L)).isEqualTo((long) threads * incrementsPerThread);
    }
}
