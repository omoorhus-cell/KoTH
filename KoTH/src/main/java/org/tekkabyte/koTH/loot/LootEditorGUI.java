package org.tekkabyte.koTH.loot;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.tekkabyte.koTH.util.LootLoreUtil;
import org.tekkabyte.koTH.util.Msg;

import java.util.List;

public class LootEditorGUI {

    public static final String TITLE_PREFIX = ChatColor.DARK_PURPLE + "Loot Table: ";

    public static Inventory create(LootTable table) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_PREFIX + table.getId());

        int slot = 0;
        for (LootEntry e : table.getEntries()) {
            if (slot >= 53) break;
            ItemStack icon = LootLoreUtil.applyEditorLore(e.getItem(), e.getMin(), e.getMax(), e.getWeight());
            inv.setItem(slot++, icon);
        }

        ItemStack info = new ItemStack(Material.NETHER_STAR);
        ItemMeta im = info.getItemMeta();
        if (im != null) {
            im.setDisplayName(Msg.color("&6&lHow to use"));
            im.setLore(List.of(
                    Msg.color("&7Put items in this GUI."),
                    Msg.color("&7Only 1 of each material is allowed."),
                    Msg.color("&7Shift+Right click an item to set"),
                    Msg.color("&7Min/Max/Weight in chat."),
                    Msg.color("&7Close GUI to save automatically.")
            ));
            info.setItemMeta(im);
        }
        inv.setItem(53, info);

        return inv;
    }
}
