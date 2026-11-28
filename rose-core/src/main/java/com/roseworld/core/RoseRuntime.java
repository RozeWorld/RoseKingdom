package com.roseworld.core;

import com.roseworld.api.PluginContext;
import com.roseworld.api.RoseAPI;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Objects;
import java.util.logging.Level;

/** Owns framework resources; all lifecycle operations are server-thread confined. */
public final class RoseRuntime implements RoseAPI, AutoCloseable {
    private final Plugin host;
    private final IdentityHashMap<Plugin, Context> contexts = new IdentityHashMap<>();
    private boolean closed;
    private final com.roseworld.api.database.DatabaseService database;
    public RoseRuntime(Plugin host, com.roseworld.api.database.DatabaseService database) {
        this.host = Objects.requireNonNull(host);
        this.database = database;
    }
    @Override public Optional<com.roseworld.api.database.DatabaseService> database() {
        return Optional.ofNullable(database);
    }

    public RoseRuntime(Plugin host) { this(host, null); }

    private void checkThread() {
        if (!host.getServer().isPrimaryThread())
            throw new IllegalStateException("Rose lifecycle requires the server thread");
    }

    @Override public PluginContext context(Plugin owner) {
        checkThread();
        if (closed || !owner.isEnabled()) throw new IllegalStateException("Plugin or framework is disabled");
        return contexts.computeIfAbsent(owner, Context::new);
    }

    @Override public <T> Optional<T> findService(Class<T> type) {
        checkThread();
        if (closed) return Optional.empty();
        return Optional.ofNullable(host.getServer().getServicesManager().load(type));
    }

    public void release(Plugin owner) {
        checkThread();
        Context context = contexts.remove(owner);
        if (context != null) {
            try { context.scope.close(); }
            catch (RuntimeException e) { host.getLogger().log(Level.SEVERE, "Cleanup failed for " + owner.getName(), e); }
        }
    }

    @Override public void close() {
        checkThread();
        if (closed) return;
        closed = true;
        for (Plugin owner : contexts.keySet().toArray(Plugin[]::new)) release(owner);
    }

    private final class Context implements PluginContext {
        private final Plugin owner;
        private final ResourceScope scope = new ResourceScope();
        private final com.roseworld.api.task.TaskService tasks;
        Context(Plugin owner) {
            this.owner = owner;
            this.tasks = new com.roseworld.core.task.PaperTasks(owner);
            scope.add(() -> host.getServer().getScheduler().cancelTasks(owner));
        }
        @Override public com.roseworld.api.task.TaskService tasks() { checkOpen(); return tasks; }
        @Override public Plugin owner() { return owner; }
        @Override public boolean isClosed() { return scope.isClosed(); }
        private void checkOpen() {
            checkThread();
            if (scope.isClosed() || closed || !owner.isEnabled())
                throw new IllegalStateException("Context is closed");
        }
        @Override public <T> void registerService(Class<T> type, T implementation) {
            checkOpen();
            var services = host.getServer().getServicesManager();
            services.register(type, implementation, owner, ServicePriority.Normal);
            scope.add(() -> services.unregister(type, implementation));
        }
        @Override public void onClose(Runnable cleanup) {
            checkOpen();
            scope.add(cleanup);
        }
    }
}
