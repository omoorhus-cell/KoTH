package org.tekkabyte.koTH.loot;

import org.bukkit.inventory.ItemStack;
import org.tekkabyte.koTH.util.LootLoreUtil;

import java.util.*;

public class LootTable {

    private final String id;
    private final List<LootEntry> entries = new ArrayList<>();
    private final Random rng = new Random();

    public LootTable(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public List<LootEntry> getEntries() {
        return entries;
    }

    public boolean hasMaterial(ItemStack item) {
        if (item == null) return false;
        ItemStack clean = LootLoreUtil.stripEditorLore(item);
        return entries.stream().anyMatch(e -> e.getItem().getType() == clean.getType());
    }

    public void upsertUniqueByMaterial(ItemStack item) {
        if (item == null) return;

        ItemStack clean = LootLoreUtil.stripEditorLore(item);
        entries.removeIf(e -> e.getItem().getType() == clean.getType());

        int maxDefault = Math.max(1, clean.getAmount());
        entries.add(new LootEntry(clean.clone(), 1, maxDefault, 1));
    }

    public void removeByMaterial(ItemStack item) {
        if (item == null) return;
        ItemStack clean = LootLoreUtil.stripEditorLore(item);
        entries.removeIf(e -> e.getItem().getType() == clean.getType());
    }

    public LootEntry getByMaterial(ItemStack item) {
        if (item == null) return null;
        ItemStack clean = LootLoreUtil.stripEditorLore(item);

        for (LootEntry e : entries) {
            if (e.getItem().getType() == clean.getType()) return e;
        }
        return null;
    }

    public LootEntry roll() {
        int total = 0;
        for (LootEntry e : entries) total += Math.max(0, e.getWeight());
        if (total <= 0) return null;

        int r = rng.nextInt(total) + 1;
        int acc = 0;
        for (LootEntry e : entries) {
            acc += Math.max(0, e.getWeight());
            if (r <= acc) return e;
        }
        return null;
    }

    public int randomAmount(LootEntry e) {
        int min = Math.max(1, e.getMin());
        int max = Math.max(min, e.getMax());
        if (max == min) return min;
        return rng.nextInt((max - min) + 1) + min;
    }
}
