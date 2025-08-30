package com.nexos.commands; 
 
import com.nexos.NexosPlugin; 
import org.bukkit.ChatColor; 
import org.bukkit.Sound; 
import org.bukkit.command.Command; 
import org.bukkit.command.CommandExecutor; 
import org.bukkit.command.CommandSender; 
import org.bukkit.entity.Player; 
 
import java.sql.Connection; 
import java.sql.PreparedStatement; 
import java.sql.ResultSet; 
import java.sql.SQLException; 
 
public class EquipoCommand implements CommandExecutor { 
    private final NexosPlugin plugin; 
 
    public EquipoCommand(NexosPlugin plugin) { 
        this.plugin = plugin; 
    } 
 
    @Override 
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) { 
        if ((sender instanceof Player)) { 
            sender.sendMessage("Solo jugadores pueden usar esto."); 
            return true; 
        } 
 
        Player player = (Player) sender; 
        String prefix = ChatColor.GRAY + "[" + ChatColor.GOLD + "Nexos" + ChatColor.GRAY + "] "; 
 
        if (args.length == 0) { 
            player.sendMessage(prefix + "Usa: /equipo crear <nombre> o /equipo unirse <nombre>"); 
            return true; 
        } 
 
        String accion = args[0].toLowerCase(); 
 
        if ("crear".equals(accion)) { 
                player.sendMessage(prefix + "Usa: /equipo crear <nombre>"); 
                return true; 
            } 
            crearEquipo(player, args[1], prefix); 
        } else if ("unirse".equals(accion)) { 
                player.sendMessage(prefix + "Usa: /equipo unirse <nombre>"); 
                return true; 
            } 
            unirseEquipo(player, args[1], prefix); 
        } else { 
            player.sendMessage(prefix + "Comandos: /equipo crear <nombre>, /equipo unirse <nombre>"); 
        } 
 
        return true; 
    } 
 
    private void crearEquipo(Player player, String nombre, String prefix) { 
            player.sendMessage(prefix + plugin.getConfig().getString("mensajes.nombre_invalido")); 
            return; 
        } 
 
        try (Connection conn = plugin.getDatabase().getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM equipos WHERE nombre = ?")) { 
 
            ps.setString(1, nombre); 
            ResultSet rs = ps.executeQuery(); 
            if (rs.next()) { 
                player.sendMessage(prefix + "❌ Ya existe un equipo con ese nombre."); 
                return; 
            } 
 
            String uuid = player.getUniqueId().toString(); 
            String nombreJugador = player.getName(); 
 
            try (PreparedStatement ps2 = conn.prepareStatement( 
                    "INSERT INTO equipos (nombre, lider_uuid, dinero) VALUES (?, ?, 0)", java.sql.Statement.RETURN_GENERATED_KEYS)) { 
                ps2.setString(1, nombre); 
                ps2.setString(2, uuid); 
                ps2.executeUpdate(); 
 
                ResultSet keys = ps2.getGeneratedKeys(); 
                if (keys.next()) { 
                    int equipoId = keys.getInt(1); 
 
                    try (PreparedStatement ps3 = conn.prepareStatement( 
                            "INSERT INTO jugadores (uuid, nombre, equipo_id) VALUES (?, ?, ?)")) { 
                        ps3.setString(1, uuid); 
                        ps3.setString(2, nombreJugador); 
                        ps3.setInt(3, equipoId); 
                        ps3.executeUpdate(); 
                    } 
                } 
            } 
 
            player.sendMessage(prefix + plugin.getConfig().getString("mensajes.equipo_creado").replace("", nombre)); 
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f); 
 
        } catch (SQLException e) { 
            player.sendMessage(prefix + "❌ Error al crear equipo: " + e.getMessage()); 
            e.printStackTrace(); 
        } 
    } 
 
    private void unirseEquipo(Player player, String nombre, String prefix) { 
        try (Connection conn = plugin.getDatabase().getConnection(); 
             PreparedStatement ps = conn.prepareStatement("SELECT id FROM equipos WHERE nombre = ?")) { 
 
            ps.setString(1, nombre); 
            ResultSet rs = ps.executeQuery(); 
            if (rs.next()) { 
                player.sendMessage(prefix + "❌ No existe ese equipo."); 
                return; 
            } 
 
            int equipoId = rs.getInt("id"); 
 
            try (PreparedStatement ps2 = conn.prepareStatement("SELECT equipo_id FROM jugadores WHERE uuid = ?")) { 
                ps2.setString(1, player.getUniqueId().toString()); 
                ResultSet rs2 = ps2.executeQuery(); 
                    player.sendMessage(prefix + plugin.getConfig().getString("mensajes.ya_en_equipo")); 
                    return; 
                } 
            } 
 
            try (PreparedStatement ps3 = conn.prepareStatement("SELECT COUNT(*) FROM jugadores WHERE equipo_id = ?")) { 
                ps3.setInt(1, equipoId); 
                ResultSet rs3 = ps3.executeQuery(); 
                rs3.next(); 
                if (rs3.getInt(1)  { 
                    player.sendMessage(prefix + plugin.getConfig().getString("mensajes.max_jugadores")); 
                    return; 
                } 
            } 
 
            try (PreparedStatement ps4 = conn.prepareStatement( 
                    "INSERT INTO jugadores (uuid, nombre, equipo_id) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE equipo_id = ?")) { 
                String uuid = player.getUniqueId().toString(); 
                ps4.setString(1, uuid); 
                ps4.setString(2, player.getName()); 
                ps4.setInt(3, equipoId); 
                ps4.setInt(4, equipoId); 
                ps4.executeUpdate(); 
            } 
 
            player.sendMessage(prefix + plugin.getConfig().getString("mensajes.unido_equipo").replace("", nombre)); 
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f); 
 
        } catch (SQLException e) { 
            player.sendMessage(prefix + "❌ Error al unirse."); 
            e.printStackTrace(); 
        } 
    } 
} 
