package com.roseworld.core;

import java.util.ArrayDeque;
import java.util.Objects;

/** Server-thread-confined cleanup stack. */
public final class ResourceScope implements AutoCloseable {
    private final ArrayDeque<Runnable> cleanups = new ArrayDeque<>();
    private boolean closed;

    public boolean isClosed() { return closed; }
    public void add(Runnable cleanup) {
        if (closed) throw new IllegalStateException("Scope is closed");
        cleanups.push(Objects.requireNonNull(cleanup));
    }
    @Override public void close() {
        if (closed) return;
        closed = true;
        RuntimeException failure = null;
        while (!cleanups.isEmpty()) {
            try { cleanups.pop().run(); }
            catch (RuntimeException e) {
                if (failure == null) failure = new IllegalStateException("Resource cleanup failed");
                failure.addSuppressed(e);
            }
        }
        if (failure != null) throw failure;
    }
}
