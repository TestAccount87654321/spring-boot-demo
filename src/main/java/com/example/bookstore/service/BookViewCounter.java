package com.example.bookstore.service;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory view counter. The lock-free way to do this:
 * a ConcurrentHashMap from book id to an AtomicLong, created with
 * computeIfAbsent (atomic on ConcurrentHashMap — two threads racing
 * to create the counter for the same book get the same instance).
 *
 * <p>Why not synchronized or a plain HashMap + long? A synchronized
 * method serialises every increment (contention); a HashMap is not
 * safe for concurrent access at all (lost updates, and in the worst
 * case an infinite loop during resize). AtomicLong.incrementAndGet()
 * is a single CAS (compare-and-swap) instruction — no lock, no
 * blocking.
 */
@Component
public class BookViewCounter {

    private final ConcurrentHashMap<Long, AtomicLong> views = new ConcurrentHashMap<>();

    /** Atomically increments and returns the new count for a book. */
    public long incrementAndGet(Long bookId) {
        return views.computeIfAbsent(bookId, id -> new AtomicLong()).incrementAndGet();
    }

    /** Current count for a book, 0 if never viewed. */
    public long getViews(Long bookId) {
        return views.getOrDefault(bookId, new AtomicLong()).get();
    }

    /** A snapshot copy — plain longs, safe to hand to any thread. */
    public Map<Long, Long> snapshot() {
        return views.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().get()));
    }
}
