package com.roseworld.core.database;
import org.junit.jupiter.api.Test;
import org.h2.jdbcx.JdbcDataSource;
import java.util.concurrent.CompletionException;
import static org.junit.jupiter.api.Assertions.*;
class JdbcDatabaseTest {
    @Test void commitsAndRollsBack() {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:rose_test;DB_CLOSE_DELAY=-1");
        try (var db = new JdbcDatabase(source, 1)) {
            db.execute(c -> { try(var s = c.createStatement()) { s.execute("CREATE TABLE sample (id INT PRIMARY KEY)"); } return null; }).join();
            db.transaction(c -> { try(var s = c.createStatement()) { s.executeUpdate("INSERT INTO sample VALUES (1)"); } return null; }).join();
            assertThrows(CompletionException.class, () -> db.transaction(c -> {
                try(var s = c.createStatement()) { s.executeUpdate("INSERT INTO sample VALUES (2)"); }
                throw new java.sql.SQLException("rollback");
            }).join());
            int count = db.execute(c -> { try(var s = c.createStatement(); var rs = s.executeQuery("SELECT COUNT(*) FROM sample")) { rs.next(); return rs.getInt(1); } }).join();
            assertEquals(1, count);
        }
    }
}
