package com.roseworld.core.database;
import com.roseworld.api.database.DatabaseService;
import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.concurrent.*;
import java.util.Objects;
public final class JdbcDatabase implements DatabaseService, AutoCloseable {
    private final DataSource source;
    private final ExecutorService executor;
    public JdbcDatabase(DataSource source, int workers) {
        this.source = Objects.requireNonNull(source);
        executor = Executors.newFixedThreadPool(workers);
    }
    @Override public <T> CompletableFuture<T> execute(Work<T> work) { return submit(work, false); }
    @Override public <T> CompletableFuture<T> transaction(Work<T> work) { return submit(work, true); }
    private <T> CompletableFuture<T> submit(Work<T> work, boolean transaction) {
        try {
            return CompletableFuture.supplyAsync(() -> {
                try (var connection = source.getConnection()) {
                    if (!transaction) return work.run(connection);
                    connection.setAutoCommit(false);
                    try {
                        T result = work.run(connection);
                        connection.commit();
                        return result;
                    } catch (SQLException | RuntimeException | Error failure) {
                        try { connection.rollback(); } catch (SQLException rollback) { failure.addSuppressed(rollback); }
                        throw failure;
                    }
                } catch (SQLException failure) { throw new CompletionException(failure); }
            }, executor);
        } catch (RejectedExecutionException failure) { return CompletableFuture.failedFuture(failure); }
    }
    @Override public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
