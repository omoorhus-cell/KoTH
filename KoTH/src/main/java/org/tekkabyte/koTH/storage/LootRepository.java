package org.tekkabyte.koTH.storage;

import org.bukkit.inventory.ItemStack;
import org.tekkabyte.koTH.loot.ItemStackSerializer;
import org.tekkabyte.koTH.loot.LootEntry;
import org.tekkabyte.koTH.util.LootLoreUtil;
import org.tekkabyte.koTH.loot.LootTable;

import java.sql.*;
import java.util.*;

public class LootRepository {

    private final LootDatabase db;

    public LootRepository(LootDatabase db) {
        this.db = db;
    }

    public LootTable loadTable(String tableId) throws SQLException {
        LootTable table = new LootTable(tableId);

        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                 SELECT material, item_base64, min_amt, max_amt, weight
                 FROM loot_entries
                 WHERE table_id = ?
                 ORDER BY material ASC
             """)) {

            ps.setString(1, tableId.toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String b64 = rs.getString("item_base64");
                    int min = rs.getInt("min_amt");
                    int max = rs.getInt("max_amt");
                    int weight = rs.getInt("weight");

                    ItemStack item = ItemStackSerializer.fromBase64(b64);
                    item = LootLoreUtil.stripEditorLore(item);

                    table.getEntries().add(new LootEntry(item, min, max, weight));
                }
            }
        }

        return table;
    }

    public Set<String> listTables() throws SQLException {
        Set<String> out = new TreeSet<>();

        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement("""
                 SELECT DISTINCT table_id FROM loot_entries ORDER BY table_id ASC
             """);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) out.add(rs.getString(1));
        }

        return out;
    }

    public void saveTable(LootTable table) throws SQLException {
        String tableId = table.getId().toLowerCase(Locale.ROOT);

        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);

            try (PreparedStatement del = c.prepareStatement("DELETE FROM loot_entries WHERE table_id = ?")) {
                del.setString(1, tableId);
                del.executeUpdate();
            }

            try (PreparedStatement ins = c.prepareStatement("""
                INSERT INTO loot_entries(table_id, material, item_base64, min_amt, max_amt, weight)
                VALUES (?, ?, ?, ?, ?, ?)
            """)) {
                for (LootEntry e : table.getEntries()) {
                    ItemStack clean = LootLoreUtil.stripEditorLore(e.getItem());

                    ins.setString(1, tableId);
                    ins.setString(2, clean.getType().name());
                    ins.setString(3, ItemStackSerializer.toBase64(clean));
                    ins.setInt(4, e.getMin());
                    ins.setInt(5, e.getMax());
                    ins.setInt(6, e.getWeight());
                    ins.addBatch();
                }
                ins.executeBatch();
            }

            c.commit();
        }
    }
}