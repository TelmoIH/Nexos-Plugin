package com.nexos; 
 
import com.nexos.commands.EquipoCommand; 
import com.nexos.listeners.BlockListener; 
import com.nexos.listeners.EntityDamageListener; 
import com.nexos.utils.DatabaseManager; 
import com.nexos.utils.HologramManager; 
import com.nexos.utils.MissionManager; 
import org.bukkit.plugin.java.JavaPlugin; 
 
public class NexosPlugin extends JavaPlugin { 
    private static NexosPlugin instance; 
    private DatabaseManager database; 
    private HologramManager hologramManager; 
    private MissionManager missionManager; 
 
    @Override 
    public void onEnable() { 
        instance = this; 
        saveDefaultConfig(); 
        database = new DatabaseManager(this); 
        hologramManager = new HologramManager(this); 
        missionManager = new MissionManager(this); 
        getCommand("equipo").setExecutor(new EquipoCommand(this)); 
        getCommand("misiones").setExecutor((s, c, l, a) -
            if (s instanceof org.bukkit.entity.Player p) { 
                missionManager.mostrarMisiones(p); 
            } 
            return true; 
        }); 
        getServer().getPluginManager().registerEvents(new BlockListener(this), this); 
        getServer().getPluginManager().registerEvents(new EntityDamageListener(this), this); 
        getServer().getScheduler().runTaskTimer(this, hologramManager::actualizarHologramas, 0L, 20L); 
        getLogger().info("✅ Plugin Nexos activado para 1.20.2"); 
    } 
 
    @Override 
    public void onDisable() { 
            try { DatabaseManager.getConnection().close(); } catch (Exception e) {} 
        } 
    } 
 
    public static NexosPlugin getInstance() { return instance; } 
    public DatabaseManager getDatabase() { return database; } 
    public HologramManager getHologramManager() { return hologramManager; } 
    public MissionManager getMissionManager() { return missionManager; } 
} 
