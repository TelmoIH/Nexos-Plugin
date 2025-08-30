package com.nexos.listeners; 
 
import com.nexos.NexosPlugin; 
import org.bukkit.ChatColor; 
import org.bukkit.Material; 
import org.bukkit.block.Block; 
import org.bukkit.entity.Player; 
import org.bukkit.event.EventHandler; 
import org.bukkit.event.Listener; 
import org.bukkit.event.block.BlockBreakEvent; 
import org.bukkit.event.block.BlockPlaceEvent; 
import org.bukkit.event.inventory.InventoryOpenEvent; 
import org.bukkit.event.player.PlayerInteractEvent; 
 
import java.sql.Connection; 
import java.sql.PreparedStatement; 
import java.sql.ResultSet; 
import java.sql.SQLException; 
 
public class BlockListener implements Listener { 
 
    private final NexosPlugin plugin; 
    private final String sinEquipo; 
 
    public BlockListener(NexosPlugin plugin) { 
        this.plugin = plugin; 
                plugin.getConfig().getString("mensajes.sin_equipo", "❌ Debes estar en un equipo.")); 
    } 
 
    @EventHandler 
    public void onBreak(BlockBreakEvent e) { 
        Player p = e.getPlayer(); 
        if (tieneEquipo(p)) { 
            e.setCancelled(true); 
            p.sendMessage(sinEquipo); 
        } 
    } 
 
    @EventHandler 
    public void onPlace(BlockPlaceEvent e) { 
        Player p = e.getPlayer(); 
        if (tieneEquipo(p)) { 
            e.setCancelled(true); 
            p.sendMessage(sinEquipo); 
        } 
    } 
 
    @EventHandler 
    public void onOpen(InventoryOpenEvent e) { 
        if (e.getPlayer() instanceof Player p) { 
            if (tieneEquipo(p)) { 
                e.setCancelled(true); 
                p.sendMessage(sinEquipo); 
            } 
        } 
    } 
 
    @EventHandler 
    public void onInteract(PlayerInteractEvent e) { 
        Block b = e.getClickedBlock(); 
        if (b == null) return; 
 
        if (b.getType() == Material.IRON_BLOCK) { 
            Player p = e.getPlayer(); 
            if (tieneEquipo(p)) { 
                p.sendMessage("§aAbriendo menú del nexo..."); 
                String soundName = plugin.getConfig().getString("sonidos.menu", "UI_BUTTON_CLICK"); 
                try { 
                    p.playSound(p.getLocation(), org.bukkit.Sound.valueOf(soundName), 1f, 1f); 
                } catch (IllegalArgumentException ex) { 
                    p.playSound(p.getLocation(), org.bukkit.Sound.UI_BUTTON_CLICK, 1f, 1f); 
                } 
            } else { 
                p.sendMessage(sinEquipo); 
                e.setCancelled(true); 
            } 
        } 
    } 
 
    private boolean tieneEquipo(Player player) { 
        try (Connection conn = NexosPlugin.getInstance().getDatabase().getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT equipo_id FROM jugadores WHERE uuid = ?")) { 
 
            ps.setString(1, player.getUniqueId().toString()); 
            ResultSet rs = ps.executeQuery(); 
 
        } catch (SQLException e) { 
            e.printStackTrace(); 
            return false; 
        } 
    } 
} 
