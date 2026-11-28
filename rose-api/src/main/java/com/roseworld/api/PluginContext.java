package com.roseworld.api;

import org.bukkit.plugin.Plugin;

/** Owner-scoped resources. Lifecycle methods must be called on the server thread. */
public interface PluginContext {
    Plugin owner();
    com.roseworld.api.task.TaskService tasks();
    boolean isClosed();
    <T> void registerService(Class<T> type, T implementation);
    /** Register cleanup in reverse registration order. */
    void onClose(Runnable cleanup);
}
