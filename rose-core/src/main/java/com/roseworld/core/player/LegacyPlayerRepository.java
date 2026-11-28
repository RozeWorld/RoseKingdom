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
