package org.tekkabyte.koTH.util;

import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public final class LootLoreUtil {

    private LootLoreUtil() {}

    private static final String MARKER = ChatColor.DARK_GRAY + "" + ChatColor.ITALIC + "KOTH_EDITOR";

    public static ItemStack applyEditorLore(ItemStack base, int min, int max, int weight) {
        if (base == null) return null;

        ItemStack icon = base.clone();
        icon.setAmount(1);

        ItemMeta meta = icon.getItemMeta();
        if (meta == null) return icon;

        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());

        lore = stripEditorLoreLines(lore);

        lore.add("");
        lore.add(MARKER);
        lore.add(Msg.color("&7Min: &e" + min));
        lore.add(Msg.color("&7Max: &e" + max));
        lore.add(Msg.color("&7Weight: &e" + weight));
        lore.add("");
        lore.add(Msg.color("&aShift+Right-Click &7to edit values"));
        lore.add(Msg.color("&cDrop item out of GUI &7to remove"));

        meta.setLore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    public static ItemStack stripEditorLore(ItemStack item) {
        if (item == null) return null;

        ItemStack clean = item.clone();
        ItemMeta meta = clean.getItemMeta();
        if (meta == null) return clean;

        List<String> lore = meta.getLore();
        if (lore == null || lore.isEmpty()) return clean;

        List<String> stripped = stripEditorLoreLines(new ArrayList<>(lore));
        if (stripped.isEmpty()) {
            meta.setLore(null);
        } else {
            meta.setLore(stripped);
        }
        clean.setItemMeta(meta);
        return clean;
    }

    private static List<String> stripEditorLoreLines(List<String> lore) {
        int markerIndex = -1;
        for (int i = 0; i < lore.size(); i++) {
            String s = lore.get(i);
            if (s == null) continue;
            if (ChatColor.stripColor(s).equals(ChatColor.stripColor(MARKER))) {
                markerIndex = i;
                break;
            }
        }

        if (markerIndex == -1) {
            return lore;
        }

        List<String> keep = new ArrayList<>(lore.subList(0, markerIndex));

        while (!keep.isEmpty()) {
            String last = keep.get(keep.size() - 1);
            if (last == null) {
                keep.remove(keep.size() - 1);
                continue;
            }
            if (ChatColor.stripColor(last).trim().isEmpty()) {
                keep.remove(keep.size() - 1);
                continue;
            }
            break;
        }

        return keep;
    }
}