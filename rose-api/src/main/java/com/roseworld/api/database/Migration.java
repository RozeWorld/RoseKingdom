package com.roseworld.api.database;
import java.util.Objects;
public record Migration(int version, String sql) {
    public Migration { if(version < 1 || Objects.requireNonNull(sql).isBlank()) throw new IllegalArgumentException("Invalid migration"); }
}
