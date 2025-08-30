package com.nexos.utils; 
 
import com.nexos.NexosPlugin; 
import java.sql.*; 
 
public class DatabaseManager { 
    private static Connection connection; 
    private final NexosPlugin plugin; 
 
    public DatabaseManager(NexosPlugin plugin) { 
        this.plugin = plugin; 
        conectar(); 
        crearTablas(); 
    } 
 
    private void conectar() { 
        try { 
            String url = "jdbc:mysql://localhost:3306/nexos_db?autoReconnect=true&useSSL=false"; 
            connection = DriverManager.getConnection(url, "root", ""); 
            plugin.getLogger().info("✅ Conexión a MySQL establecida."); 
        } catch (SQLException e) { 
            plugin.getLogger().severe("❌ Error MySQL: " + e.getMessage()); 
        } 
    } 
 
    private void crearTablas() { 
        try (Statement stmt = connection.createStatement()) { 
                CREATE TABLE IF NOT EXISTS equipos ( 
                    id INT AUTO_INCREMENT PRIMARY KEY, 
                    nombre VARCHAR(25) UNIQUE NOT NULL, 
                    lider_uuid VARCHAR(36) NOT NULL, 
                    dinero BIGINT DEFAULT 0, 
                    nivel_nexo INT DEFAULT 0, 
                    vida_actual DOUBLE DEFAULT 100, 
                    vida_max DOUBLE DEFAULT 100, 
                    pos_x DOUBLE, 
                    pos_y DOUBLE, 
                    pos_z DOUBLE, 
                    world VARCHAR(50), 
                    ultima_rotura BIGINT DEFAULT 0 
 
                CREATE TABLE IF NOT EXISTS jugadores ( 
                    uuid VARCHAR(36) PRIMARY KEY, 
                    nombre VARCHAR(16) NOT NULL, 
                    equipo_id INT, 
                    FOREIGN KEY (equipo_id) REFERENCES equipos(id) ON DELETE SET NULL 
 
                CREATE TABLE IF NOT EXISTS homes ( 
                    id INT AUTO_INCREMENT PRIMARY KEY, 
                    equipo_id INT, 
                    nombre VARCHAR(20), 
                    x DOUBLE, 
                    y DOUBLE, 
                    z DOUBLE, 
                    mundo VARCHAR(50), 
                    FOREIGN KEY (equipo_id) REFERENCES equipos(id) ON DELETE CASCADE 
 
                CREATE TABLE IF NOT EXISTS misiones_completadas ( 
                    jugador_uuid VARCHAR(36), 
                    mision_id INT, 
                    PRIMARY KEY (jugador_uuid, mision_id) 
        } catch (SQLException e) { 
            plugin.getLogger().severe("❌ Error al crear tablas: " + e.getMessage()); 
        } 
    } 
 
    public static Connection getConnection() { return connection; } 
} 
