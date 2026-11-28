package com.roseworld.core.database;
import com.roseworld.api.database.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.sql.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
public final class MySqlMigrations implements MigrationService {
    private final DatabaseService db;
    public MySqlMigrations(DatabaseService db) { this.db = Objects.requireNonNull(db); }
    private static String checksum(String sql) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(sql.getBytes(StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    @Override public CompletableFuture<Void> migrate(String namespace, List<Migration> migrations) {
        if (!namespace.matches("[a-z0-9_]{1,48}")) throw new IllegalArgumentException("Invalid namespace");
        var ordered = new ArrayList<>(migrations);
        ordered.sort(Comparator.comparingInt(Migration::version));
        for (int i=0;i<ordered.size();i++) if(ordered.get(i).version()!=i+1) throw new IllegalArgumentException("Versions must be consecutive from 1");
        return db.execute(connection -> {
            String lock = "rose_migration_" + namespace;
            try(var s=connection.prepareStatement("SELECT GET_LOCK(?, 10)")) {
                s.setString(1,lock);
                try(var rs=s.executeQuery()) { if(!rs.next() || rs.getInt(1)!=1) throw new SQLException("Migration lock unavailable"); }
            }
            try {
                try(var s=connection.createStatement()) {
                    s.executeUpdate("CREATE TABLE IF NOT EXISTS rose_schema_history (namespace VARCHAR(48) NOT NULL, version INT NOT NULL, checksum CHAR(64) NOT NULL, state VARCHAR(16) NOT NULL, PRIMARY KEY(namespace, version))");
                }
                int applied=0;
                try(var s=connection.prepareStatement("SELECT version, checksum, state FROM rose_schema_history WHERE namespace=? ORDER BY version")) {
                    s.setString(1,namespace);
                    try(var rs=s.executeQuery()) {
                        while(rs.next()) {
                            int version=rs.getInt(1);
                            if(version!=applied+1 || version>ordered.size() || !checksum(ordered.get(version-1).sql()).equals(rs.getString(2)) || !"applied".equals(rs.getString(3))) throw new SQLException("Migration history mismatch or incomplete migration: "+namespace+" version "+version);
                            applied++;
                        }
                    }
                }
                for(int i=applied;i<ordered.size();i++) {
                    var migration=ordered.get(i);
                    try(var s=connection.prepareStatement("INSERT INTO rose_schema_history(namespace,version,checksum,state) VALUES (?,?,?,'pending')")) {
                        s.setString(1,namespace);s.setInt(2,migration.version());s.setString(3,checksum(migration.sql()));s.executeUpdate();
                    }
                    try(var s=connection.createStatement()) { s.execute(migration.sql()); }
                    try(var s=connection.prepareStatement("UPDATE rose_schema_history SET state='applied' WHERE namespace=? AND version=?")) {
                        s.setString(1,namespace);s.setInt(2,migration.version());s.executeUpdate();
                    }
                }
                return null;
            } finally {
                try(var s=connection.prepareStatement("SELECT RELEASE_LOCK(?)")) { s.setString(1,lock);s.execute(); }
            }
        });
    }
}
