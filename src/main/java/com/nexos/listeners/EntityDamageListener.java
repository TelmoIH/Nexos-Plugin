package com.nexos.listeners; 
 
import com.nexos.NexosPlugin; 
import org.bukkit.Bukkit; 
import org.bukkit.ChatColor; 
import org.bukkit.Location; 
import org.bukkit.Material; 
import org.bukkit.block.Block; 
import org.bukkit.entity.Player; 
import org.bukkit.event.EventHandler; 
import org.bukkit.event.Listener; 
 
import java.sql.Connection; 
import java.sql.PreparedStatement; 
import java.sql.ResultSet; 
import java.sql.SQLException; 
 
public class EntityDamageListener implements Listener { 
 
    private final NexosPlugin plugin; 
 
    public EntityDamageListener(NexosPlugin plugin) { 
        this.plugin = plugin; 
    } 
 
    @EventHandler 
    public void onDamage(EntityDamageByEntityEvent e) { 
 
        Player atacante = (Player) e.getDamager(); 
        Player defensor = (Player) e.getEntity(); 
 
        Block frente = defensor.getTargetBlock(null, 5); 
            atacarNexo(atacante, frente.getLocation()); 
            e.setCancelled(true); 
        } 
    } 
 
    private void atacarNexo(Player atacante, Location loc) { 
        try (Connection conn = plugin.getDatabase().getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT vida_actual, vida_max, nombre FROM equipos WHERE pos_x = ? AND pos_y = ? AND pos_z = ? AND world = ?")) { 
 
            ps.setDouble(1, loc.getX()); 
            ps.setDouble(2, loc.getY()); 
            ps.setDouble(3, loc.getZ()); 
            ps.setString(4, loc.getWorld().getName()); 
            ResultSet rs = ps.executeQuery(); 
            if (rs.next()) { 
                double vida = rs.getDouble("vida_actual"); 
                double nuevaVida = vida - atacante.getInventory().getItemInMainHand().getType().getMaxDurability(); 
                nuevaVida = Math.max(0, nuevaVida); 
 
                    // Aquí iría el robo de dinero y destrucción 
                    loc.getBlock().setType(Material.BEDROCK); 
                    String nombreDefensor = rs.getString("nombre"); 
                    String nombreAtacante = obtenerNombreEquipo(atacante); 
                    String msg = plugin.getConfig().getString("mensajes.nexo_destruido") 
                            .replace("", nombreDefensor) 
                            .replace("", nombreAtacante); 
                    atacante.playSound(atacante.getLocation(), org.bukkit.Sound.valueOf(plugin.getConfig().getString("sonidos.nexo_roto")), 1f, 1f); 
                } else { 
                    // Actualizar vida 
                    try (PreparedStatement ps2 = conn.prepareStatement("UPDATE equipos SET vida_actual = ? WHERE pos_x = ? AND pos_y = ? AND pos_z = ? AND world = ?")) { 
                        ps2.setDouble(1, nuevaVida); 
                        ps2.setDouble(2, loc.getX()); 
                        ps2.setDouble(3, loc.getY()); 
                        ps2.setDouble(4, loc.getZ()); 
                        ps2.setString(5, loc.getWorld().getName()); 
                        ps2.executeUpdate(); 
                    } 
                } 
            } 
        } catch (SQLException e) { 
            e.printStackTrace(); 
        } 
    } 
 
    private String obtenerNombreEquipo(Player player) { 
        // Implementar consulta a la base de datos 
        return "EquipoDesconocido"; 
    } 
} 
