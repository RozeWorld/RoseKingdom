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

    @Override public void onEnable() {
        runtime = new RoseRuntime(this);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getServicesManager().register(RoseAPI.class, runtime, this, ServicePriority.Normal);
        getLogger().info("RoseKingdom framework enabled.");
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
    }
}
