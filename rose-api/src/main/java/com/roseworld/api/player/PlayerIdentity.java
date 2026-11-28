package com.roseworld.api.player;
import java.util.UUID;
import java.time.Instant;
public record PlayerIdentity(int id, UUID uuid, String name, Instant joinedAt) {}
