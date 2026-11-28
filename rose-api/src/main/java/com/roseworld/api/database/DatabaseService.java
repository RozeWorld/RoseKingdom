package com.roseworld.api.database;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
public interface DatabaseService {
    @FunctionalInterface interface Work<T> { T run(Connection connection) throws SQLException; }
    <T> CompletableFuture<T> execute(Work<T> work);
    <T> CompletableFuture<T> transaction(Work<T> work);
}
