package com.roseworld.api.database;
import java.util.List;
import java.util.concurrent.CompletableFuture;
public interface MigrationService {
    CompletableFuture<Void> migrate(String namespace, List<Migration> migrations);
}
