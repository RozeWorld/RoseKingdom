package com.roseworld.core.player;
import com.roseworld.api.database.DatabaseService;
import com.roseworld.api.player.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.sql.*;
/** Reads legacy identities without modifying row IDs or rank data. */
public final class LegacyPlayerRepository implements PlayerService {
    private final DatabaseService db;
    public LegacyPlayerRepository(DatabaseService db) { this.db = Objects.requireNonNull(db); }
    @Override public CompletableFuture<Optional<PlayerIdentity>> find(UUID uuid) { return lookup("uuid", uuid.toString()); }
    @Override public CompletableFuture<Optional<PlayerIdentity>> find(int id) { return lookup("rowid", id); }
    @Override public CompletableFuture<PlayerIdentity> register(UUID uuid, String name) {
        Objects.requireNonNull(uuid);
        if (name == null || !name.matches("[A-Za-z0-9_]{1,16}")) throw new IllegalArgumentException("Invalid player name");
        return db.execute(connection -> {
            String lock = "rose_player_" + uuid;
            try (var s = connection.prepareStatement("SELECT GET_LOCK(?, 10)")) {
                s.setString(1, lock);
                try (var rs = s.executeQuery()) { if (!rs.next() || rs.getInt(1) != 1) throw new SQLException("Player lock unavailable"); }
            }
            try {
                PlayerIdentity existing = null;
                try (var s = connection.prepareStatement("SELECT rowid, name, join_date FROM rk_user WHERE uuid=?")) {
                    s.setString(1, uuid.toString());
                    try (var rs = s.executeQuery()) {
                        if (rs.next()) {
                            var joined = rs.getTimestamp("join_date");
                            existing = new PlayerIdentity(rs.getInt("rowid"), uuid, name, joined == null ? null : joined.toInstant());
                            if (rs.next()) throw new SQLException("Duplicate player UUID");
                        }
                    }
                }
                if (existing != null) {
                    try (var s = connection.prepareStatement("UPDATE rk_user SET name=? WHERE rowid=?")) {
                        s.setString(1, name); s.setInt(2, existing.id()); s.executeUpdate();
                    }
                    return existing;
                }
                var joined = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
                try (var s = connection.prepareStatement("INSERT INTO rk_user(name,uuid,rk_rank,join_date,vanished) VALUES (?,?,'DEFAULT',?,FALSE)", Statement.RETURN_GENERATED_KEYS)) {
                    s.setString(1,name); s.setString(2,uuid.toString()); s.setTimestamp(3,Timestamp.from(joined)); s.executeUpdate();
                    try(var keys=s.getGeneratedKeys()) {
                        if(!keys.next()) throw new SQLException("Missing generated player ID");
                        return new PlayerIdentity(keys.getInt(1),uuid,name,joined);
                    }
                }
            } finally {
                try(var s=connection.prepareStatement("SELECT RELEASE_LOCK(?)")) { s.setString(1,lock); s.execute(); }
            }
        });
    }
    private CompletableFuture<Optional<PlayerIdentity>> lookup(String column, Object value) {
        return db.execute(connection -> {
            try (var statement = connection.prepareStatement("SELECT rowid, uuid, name, join_date FROM rk_user WHERE " + column + " = ?")) {
                statement.setObject(1, value);
                try (var rows = statement.executeQuery()) {
                    if (!rows.next()) return Optional.empty();
                    var joined = rows.getTimestamp("join_date");
                    var identity = new PlayerIdentity(rows.getInt("rowid"), UUID.fromString(rows.getString("uuid")), rows.getString("name"), joined == null ? null : joined.toInstant());
                    if (rows.next()) throw new SQLException("Duplicate player identity");
                    return Optional.of(identity);
                }
            }
        });
    }
}
