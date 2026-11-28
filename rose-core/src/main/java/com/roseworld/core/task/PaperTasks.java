package com.roseworld.core.task;
import com.roseworld.api.task.TaskService;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
public final class PaperTasks implements TaskService {
    private final Plugin owner;
    public PaperTasks(Plugin owner) { this.owner = owner; }
    private org.bukkit.scheduler.BukkitScheduler scheduler() { return owner.getServer().getScheduler(); }
    public BukkitTask sync(Runnable action) { return scheduler().runTask(owner, action); }
    public BukkitTask later(long ticks, Runnable action) { return scheduler().runTaskLater(owner, action, ticks); }
    public BukkitTask repeat(long delay, long period, Runnable action) { return scheduler().runTaskTimer(owner, action, delay, period); }
    public BukkitTask async(Runnable action) { return scheduler().runTaskAsynchronously(owner, action); }
}
