package com.roseworld.api.gui;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryClickEvent;
import java.util.function.Consumer;
public interface GuiService {
    void open(Player player, Inventory inventory, Consumer<InventoryClickEvent> click);
    void close(Player player);
}
