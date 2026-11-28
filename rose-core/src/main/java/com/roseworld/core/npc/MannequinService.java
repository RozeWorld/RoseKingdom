package com.roseworld.core.npc;
import com.roseworld.api.npc.NpcService;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;
public final class MannequinService implements NpcService, AutoCloseable {
    private final Map<NamespacedKey,Entity> entities=new HashMap<>();
    private final NamespacedKey marker;
    public MannequinService(org.bukkit.plugin.Plugin plugin) { marker=new NamespacedKey(plugin,"npc_id"); }
    public Entity spawn(NamespacedKey id, Location location) {
        if(!Bukkit.isPrimaryThread()) throw new IllegalStateException("Server thread required");
        if(entities.containsKey(id)) throw new IllegalArgumentException("Duplicate NPC ID");
        var entity=location.getWorld().spawnEntity(location,EntityType.valueOf("MANNEQUIN"));
        entity.setPersistent(false);
        entity.getPersistentDataContainer().set(marker,PersistentDataType.STRING,id.toString());
        entities.put(id,entity);
        return entity;
    }
    public boolean remove(NamespacedKey id) {
        if(!Bukkit.isPrimaryThread()) throw new IllegalStateException("Server thread required");
        var entity=entities.remove(id);
        if(entity==null) return false;
        entity.remove();return true;
    }
    public void close() { for(var id:List.copyOf(entities.keySet())) remove(id); }
}
