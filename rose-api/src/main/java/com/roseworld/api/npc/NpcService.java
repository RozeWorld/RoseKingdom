package com.roseworld.api.npc;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.NamespacedKey;
public interface NpcService {
    Entity spawn(NamespacedKey id, Location location);
    boolean remove(NamespacedKey id);
}
