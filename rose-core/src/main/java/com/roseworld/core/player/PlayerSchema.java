package com.roseworld.core.player;
import com.roseworld.api.database.Migration;
import java.util.List;
public final class PlayerSchema {
    private PlayerSchema() {}
    public static List<Migration> migrations() {
        return List.of(new Migration(1, "CREATE TABLE IF NOT EXISTS rk_user (rowid INT NOT NULL AUTO_INCREMENT PRIMARY KEY, name VARCHAR(16), uuid VARCHAR(64), rk_rank VARCHAR(100), join_date TIMESTAMP, vanished BOOLEAN, INDEX(uuid))"));
    }
}
