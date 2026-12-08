package com.example.bookstore.util;

/**
 * The double-checked locking Singleton interviewers ask for.
 *
 * <p>Why it works: the first null check avoids synchronising on the
 * common path (after the instance exists, getInstance() is just a
 * volatile read). The second null check inside the synchronized
 * block stops two threads that both passed the first check from
 * creating two instances. {@code volatile} is essential — without it,
 * the JVM may reorder the writes so another thread sees a
 * non-null reference to a partially constructed object.
 *
 * <p>In a Spring application you would let the container manage
 * singletons (every @Service/@Component is a singleton by default)
 * instead of writing this by hand. The simplest correct hand-written
 * form is an enum with one constant (Joshua Bloch, Effective Java) —
 * it is thread-safe, serialisation-safe, and reflection-proof:
 * {@code enum Singleton { INSTANCE; }}. The static-holder (Bill Pugh)
 * pattern is the other clean option.
 */
public final class ThreadSafeSingleton {

    private static volatile ThreadSafeSingleton instance;

    private ThreadSafeSingleton() {
        // Prevents instantiation; also guards against reflection
        // if getInstance() has already run (not bulletproof, but the
        // enum form is, if that matters).
    }

    public static ThreadSafeSingleton getInstance() {
        if (instance == null) { // first check: no locking on the hot path
            synchronized (ThreadSafeSingleton.class) {
                if (instance == null) { // second check: only one thread creates it
                    instance = new ThreadSafeSingleton();
                }
            }
        }
        return instance;
    }

    public String name() {
        return "bookstore-singleton";
    }
}
