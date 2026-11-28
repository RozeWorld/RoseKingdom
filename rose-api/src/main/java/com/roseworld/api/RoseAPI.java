package com.roseworld.api;

import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicesManager;

/** Shared framework entry point, provided by RoseKingdom at runtime. */
public interface RoseAPI {
    PluginContext context(Plugin owner);
    <T> java.util.Optional<T> findService(Class<T> type);

    static RoseAPI require(Plugin consumer) {
        ServicesManager services = consumer.getServer().getServicesManager();
        RoseAPI api = services.load(RoseAPI.class);
        if (api == null) throw new IllegalStateException("RoseKingdom API is unavailable");
        return api;
    }
}
