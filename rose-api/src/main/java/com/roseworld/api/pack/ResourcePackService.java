package com.roseworld.api.pack;
import org.bukkit.entity.Player;
public interface ResourcePackService {
    boolean configured();
    void send(Player player);
}
