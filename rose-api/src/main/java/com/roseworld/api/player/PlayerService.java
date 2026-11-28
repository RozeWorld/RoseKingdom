package com.roseworld.api.player;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
public interface PlayerService {
    CompletableFuture<Optional<PlayerIdentity>> find(UUID uuid);
    CompletableFuture<Optional<PlayerIdentity>> find(int id);
}
