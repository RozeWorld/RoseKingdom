package com.roseworld.paper;

import com.roseworld.api.RoseAPI;
import com.roseworld.core.RoseRuntime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class RoseKingdom extends JavaPlugin implements Listener {
    private RoseRuntime runtime;
    private java.util.concurrent.CompletableFuture<Void> playerSchema;
    private com.roseworld.api.player.PlayerService players;
    private com.roseworld.core.npc.MannequinService npcs;
    private com.roseworld.core.database.JdbcDatabase database;
    private com.zaxxer.hikari.HikariDataSource pool;

    @Override public void onEnable() {
        saveDefaultConfig();
        if (getConfig().getBoolean("database.enabled")) {
            try {
                var settings = new com.zaxxer.hikari.HikariConfig();
                settings.setJdbcUrl(getConfig().getString("database.url"));
                settings.setUsername(getConfig().getString("database.username"));
                String password = System.getenv("ROSE_DB_PASSWORD");
                settings.setPassword(password != null ? password : getConfig().getString("database.password", ""));
                settings.setMaximumPoolSize(getConfig().getInt("database.pool-size", 8));
                settings.setConnectionTimeout(5000);
                settings.setInitializationFailTimeout(5000);
                settings.setDriverClassName("com.mysql.cj.jdbc.Driver");
                pool = new com.zaxxer.hikari.HikariDataSource(settings);
                database = new com.roseworld.core.database.JdbcDatabase(pool, getConfig().getInt("database.workers", 4));
            } catch (RuntimeException failure) {
                getLogger().log(java.util.logging.Level.SEVERE, "Database initialization failed", failure);
                getServer().getPluginManager().disablePlugin(this);
                return;
            }
        }
        runtime = new RoseRuntime(this, database);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getServicesManager().register(RoseAPI.class, runtime, this, ServicePriority.Normal);
        if (database != null) {
            players = new com.roseworld.core.player.LegacyPlayerRepository(database);
            playerSchema = new com.roseworld.core.database.MySqlMigrations(database).migrate("rosekingdom", com.roseworld.core.player.PlayerSchema.migrations());
            getServer().getServicesManager().register(com.roseworld.api.player.PlayerService.class, players, this, ServicePriority.Normal);
            playerSchema.whenComplete((ignored,error) -> { if(error!=null) getLogger().log(java.util.logging.Level.SEVERE,"Player schema initialization failed",error); });
        }
        if (database != null) getServer().getServicesManager().register(
            com.roseworld.api.database.MigrationService.class,
            new com.roseworld.core.database.MySqlMigrations(database), this, ServicePriority.Normal);
        var services=getServer().getServicesManager();
        var gui=new com.roseworld.core.gui.PaperGuiService();
        getServer().getPluginManager().registerEvents(gui,this);
        services.register(com.roseworld.api.gui.GuiService.class,gui,this,ServicePriority.Normal);
        npcs=new com.roseworld.core.npc.MannequinService(this);
        services.register(com.roseworld.api.npc.NpcService.class,npcs,this,ServicePriority.Normal);
        services.register(com.roseworld.api.pack.ResourcePackService.class,
            new com.roseworld.core.pack.PaperResourcePacks(getConfig().getString("resource-pack.url",""),getConfig().getString("resource-pack.sha1","")),this,ServicePriority.Normal);
        getLogger().info("RoseKingdom framework enabled.");
    }

    @EventHandler public void onPreLogin(org.bukkit.event.player.AsyncPlayerPreLoginEvent event) {
        if (players == null) return;
        try {
            playerSchema.thenCompose(ignored -> players.register(event.getUniqueId(),event.getName())).get(20,java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception failure) {
            if(failure instanceof InterruptedException) Thread.currentThread().interrupt();
            getLogger().log(java.util.logging.Level.WARNING,"Player registration failed",failure);
            event.disallow(org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result.KICK_OTHER,"Player database unavailable. Please try again later.");
        }
    }

    @EventHandler public void onPluginDisable(PluginDisableEvent event) {
        if (runtime != null && event.getPlugin() != this) runtime.release(event.getPlugin());
    }

    @Override public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (runtime != null) {
            runtime.close();
            runtime = null;
        }
        if (npcs != null) { npcs.close(); npcs=null; }
        if (database != null) { database.close(); database = null; }
        if (pool != null) { pool.close(); pool = null; }
    }
}
