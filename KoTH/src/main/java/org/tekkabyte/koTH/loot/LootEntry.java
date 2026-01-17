package org.tekkabyte.koTH.loot;

import org.bukkit.inventory.ItemStack;

public class LootEntry {
    private ItemStack item;
    private int min;
    private int max;
    private int weight;

    public LootEntry(ItemStack item, int min, int max, int weight) {
        this.item = item;
        this.min = min;
        this.max = max;
        this.weight = weight;
    }

    public ItemStack getItem() { return item; }
    public int getMin() { return min; }
    public int getMax() { return max; }
    public int getWeight() { return weight; }

    public void setMin(int min) { this.min = min; }
    public void setMax(int max) { this.max = max; }
    public void setWeight(int weight) { this.weight = weight; }
}
