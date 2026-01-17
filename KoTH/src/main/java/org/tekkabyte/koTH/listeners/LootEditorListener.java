package org.tekkabyte.koTH.listeners;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.tekkabyte.koTH.KoTH;
import org.tekkabyte.koTH.loot.*;
import org.tekkabyte.koTH.util.LootLoreUtil;
import org.tekkabyte.koTH.util.Msg;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LootEditorListener implements Listener {

    private final KoTH plugin;

    public LootEditorListener(KoTH plugin) {
        this.plugin = plugin;
    }

    private boolean isLootGui(InventoryView view) {
        if (view == null || view.getTitle() == null) return false;
        String title = ChatColor.stripColor(view.getTitle()).toLowerCase(Locale.ROOT);
        String prefix = ChatColor.stripColor(LootEditorGUI.TITLE_PREFIX).toLowerCase(Locale.ROOT);
        return title.startsWith(prefix);
    }

    private String tableId(InventoryView view) {
        String stripped = ChatColor.stripColor(view.getTitle());
        String prefix = ChatColor.stripColor(LootEditorGUI.TITLE_PREFIX);
        return stripped.substring(prefix.length()).trim();
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!isLootGui(e.getView())) return;
        if (e.getClickedInventory() == null) return;

        String id = tableId(e.getView());
        LootTable table = plugin.getKothManager().getOrCreateLootTable(id);

        if (e.getClickedInventory().equals(e.getView().getTopInventory()) && e.getSlot() == 53) {
            e.setCancelled(true);
            return;
        }

        if (e.getClickedInventory().equals(e.getView().getTopInventory())
                && e.getCurrentItem() != null
                && e.isShiftClick()
                && (e.getClick() == ClickType.RIGHT || e.getClick() == ClickType.SHIFT_RIGHT)) {

            p.closeInventory();
            ItemStack cleanClicked = LootLoreUtil.stripEditorLore(e.getCurrentItem());
            LootEntry entry = table.getByMaterial(cleanClicked);
            if (entry == null) return;

            e.setCancelled(true);

            plugin.getChatInputManager().await(p, (input) -> {
                int[] nums = extractThreeInts(input);
                if (nums == null) {
                    p.sendMessage(Msg.color("&cInvalid format. Send 3 integers: &emin max weight &7(example: &e1 3 10&7)"));
                    return;
                }

                int min = nums[0], max = nums[1], weight = nums[2];

                if (min < 1 || max < 1 || weight < 0) {
                    p.sendMessage(Msg.color("&cMin/max must be >= 1. Weight must be >= 0."));
                    return;
                }
                if (max < min) {
                    p.sendMessage(Msg.color("&cMax must be >= min."));
                    return;
                }

                entry.setMin(min);
                entry.setMax(max);
                entry.setWeight(weight);

                p.openInventory(LootEditorGUI.create(table));
                p.sendMessage(Msg.color("&aUpdated!"));
            });

            return;
        }

        if (e.getClickedInventory().equals(e.getView().getBottomInventory())
                && e.isShiftClick()
                && e.getCurrentItem() != null) {

            ItemStack moving = LootLoreUtil.stripEditorLore(e.getCurrentItem());
            if (table.hasMaterial(moving)) {
                e.setCancelled(true);
                p.sendMessage(Msg.color("&cThat material already exists in this loot table."));
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (!isLootGui(e.getView())) return;

        String id = tableId(e.getView());
        LootTable table = plugin.getKothManager().getOrCreateLootTable(id);

        ItemStack cursor = LootLoreUtil.stripEditorLore(e.getOldCursor());
        if (cursor != null && table.hasMaterial(cursor)) {
            for (int slot : e.getRawSlots()) {
                if (slot < e.getView().getTopInventory().getSize()) {
                    e.setCancelled(true);
                    p.sendMessage(Msg.color("&cThat material already exists in this loot table."));
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player p)) return;
        if (!isLootGui(e.getView())) return;

        String id = tableId(e.getView());
        LootTable table = plugin.getKothManager().getOrCreateLootTable(id);

        Map<String, LootEntry> oldByType = new HashMap<>();
        for (LootEntry le : table.getEntries()) {
            oldByType.put(le.getItem().getType().name(), le);
        }

        table.getEntries().clear();

        for (ItemStack it : e.getView().getTopInventory().getContents()) {
            if (it == null || it.getType().isAir()) continue;
            if (it.getType() == Material.NETHER_STAR) continue;

            ItemStack clean = LootLoreUtil.stripEditorLore(it);
            String key = clean.getType().name();

            if (oldByType.containsKey(key)) {
                LootEntry old = oldByType.get(key);
                table.getEntries().add(new LootEntry(clean.clone(), old.getMin(), old.getMax(), old.getWeight()));
            } else {
                int maxDefault = Math.max(1, clean.getAmount());
                table.getEntries().add(new LootEntry(clean.clone(), 1, maxDefault, 1));
            }
        }

        plugin.getKothManager().saveLootTableToDb(table);

        p.sendMessage(Msg.color("&aSaved loot table &e" + id + "&a to DB."));
    }

    private static int[] extractThreeInts(String input) {
        if (input == null) return null;
        Matcher m = Pattern.compile("-?\\d+").matcher(input);
        int[] out = new int[3];
        int i = 0;
        while (m.find() && i < 3) out[i++] = Integer.parseInt(m.group());
        return i == 3 ? out : null;
    }
}
