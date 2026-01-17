package org.tekkabyte.koTH.storage;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;

public class LootDatabase {

    private final JavaPlugin plugin;
    private final String jdbcUrl;

    public LootDatabase(JavaPlugin plugin) {
        this.plugin = plugin;
        File file = new File(plugin.getDataFolder(), "loot.db");
        this.jdbcUrl = "jdbc:sqlite:" + file.getAbsolutePath();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public void init() {
        plugin.getDataFolder().mkdirs();

        try (Connection c = getConnection();
             Statement st = c.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS loot_entries (
                  table_id TEXT NOT NULL,
                  material TEXT NOT NULL,
                  item_base64 TEXT NOT NULL,
                  min_amt INTEGER NOT NULL,
                  max_amt INTEGER NOT NULL,
                  weight INTEGER NOT NULL,
                  PRIMARY KEY (table_id, material)
                );
            """);

            st.executeUpdate("""
                CREATE INDEX IF NOT EXISTS idx_loot_table
                ON loot_entries(table_id);
            """);

        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to init loot database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}