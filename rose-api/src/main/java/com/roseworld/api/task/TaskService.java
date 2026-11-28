package com.roseworld.api.task;
import org.bukkit.scheduler.BukkitTask;
public interface TaskService {
    BukkitTask sync(Runnable action);
    BukkitTask later(long ticks, Runnable action);
    BukkitTask repeat(long delay, long period, Runnable action);
    BukkitTask async(Runnable action);
}
