package com.roseworld.core.gui;
import com.roseworld.api.gui.GuiService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import java.util.*;
import java.util.function.Consumer;
public final class PaperGuiService implements GuiService, Listener {
    private record Session(Inventory inventory, Consumer<InventoryClickEvent> click) {}
    private final Map<UUID,Session> sessions = new HashMap<>();
    public void open(Player player, Inventory inventory, Consumer<InventoryClickEvent> click) {
        close(player);
        player.openInventory(inventory);
        if(player.getOpenInventory().getTopInventory()==inventory) sessions.put(player.getUniqueId(),new Session(inventory,click));
    }
    public void close(Player player) {
        var session=sessions.remove(player.getUniqueId());
        if(session!=null && player.getOpenInventory().getTopInventory()==session.inventory()) player.closeInventory();
    }
    @EventHandler public void click(InventoryClickEvent event) {
        var session=sessions.get(event.getWhoClicked().getUniqueId());
        if(session==null || event.getView().getTopInventory()!=session.inventory()) return;
        event.setCancelled(true);
        if(event.getRawSlot()>=0 && event.getRawSlot()<session.inventory().getSize()) session.click().accept(event);
    }
    @EventHandler public void drag(InventoryDragEvent event) {
        var session=sessions.get(event.getWhoClicked().getUniqueId());
        if(session!=null && event.getView().getTopInventory()==session.inventory()) event.setCancelled(true);
    }
    @EventHandler public void closed(InventoryCloseEvent event) {
        sessions.computeIfPresent(event.getPlayer().getUniqueId(),(id,s)->s.inventory()==event.getInventory()?null:s);
    }
}
