package org.tekkabyte.koTH.managers;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.configuration.ConfigurationSection;
import org.tekkabyte.koTH.KoTH;
import org.tekkabyte.koTH.koth.ActiveKoth;
import org.tekkabyte.koTH.koth.KothDef;
import org.tekkabyte.koTH.loot.LootEntry;
import org.tekkabyte.koTH.util.LootLoreUtil;
import org.tekkabyte.koTH.loot.LootTable;
import org.tekkabyte.koTH.util.Msg;
import org.tekkabyte.koTH.util.WorldGuardUtil;

import java.util.*;

public class KothManager {

    private final KoTH plugin;

    private final Map<String, KothDef> defs = new HashMap<>();
    private final Map<String, ActiveKoth> active = new HashMap<>();
    private final Map<String, LootTable> lootTables = new HashMap<>();

    private int serverSecond = 0;

    public KothManager(KoTH plugin) {
        this.plugin = plugin;
    }

    public Map<String, KothDef> getDefs() { return defs; }
    public Map<String, LootTable> getLootTables() { return lootTables; }

    public LootTable getOrCreateLootTable(String id) {
        return lootTables.computeIfAbsent(id.toLowerCase(Locale.ROOT), LootTable::new);
    }

    public KothDef getDef(String id) {
        if (id == null) return null;
        return defs.get(id.toLowerCase(Locale.ROOT));
    }

    public void reloadAll() {
        defs.clear();
        active.clear();
        lootTables.clear();

        loadKothsFromConfig();
        loadLootTablesFromDb();
    }

    private void loadKothsFromConfig() {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection("koths");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            ConfigurationSection k = sec.getConfigurationSection(id);
            if (k == null) continue;

            String world = k.getString("world", "world");
            String region = k.getString("region", id);
            int capture = k.getInt("capture-seconds", 60);
            String loot = k.getString("loot-table", "default");
            int rolls = k.getInt("rolls-per-win", 5);

            defs.put(id.toLowerCase(Locale.ROOT), new KothDef(id, world, region, capture, loot, rolls));
        }
    }

    private void loadLootTablesFromDb() {
        try {
            for (String tableId : plugin.getLootRepository().listTables()) {
                LootTable table = plugin.getLootRepository().loadTable(tableId);
                lootTables.put(tableId.toLowerCase(Locale.ROOT), table);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load loot tables from DB: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void saveLootTableToDb(LootTable table) {
        try {
            plugin.getLootRepository().saveTable(table);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to save loot table '" + table.getId() + "': " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Map<String, ActiveKoth> getActiveKoths() {
        return Collections.unmodifiableMap(active);
    }

    public void start(String id) {
        KothDef def = getDef(id);
        if (def == null) return;
        active.put(def.getId().toLowerCase(Locale.ROOT), new ActiveKoth(def));
        Bukkit.broadcastMessage(Msg.get("started").replace("{id}", def.getId()));
    }

    public void stop(String id, boolean announce) {
        ActiveKoth ak = active.remove(id.toLowerCase(Locale.ROOT));
        if (ak != null && announce) {
            Bukkit.broadcastMessage(Msg.get("stopped").replace("{id}", ak.getDef().getId()));
        }
    }

    public void tick() {
        serverSecond++;
        if (active.isEmpty()) return;

        List<Integer> announceAt = plugin.getConfig().getIntegerList("broadcast.capture-seconds");
        int contestedEvery = plugin.getConfig().getInt("broadcast.contested-every-seconds", 10);

        for (ActiveKoth ak : new ArrayList<>(active.values())) {
            KothDef def = ak.getDef();

            World world = Bukkit.getWorld(def.getWorld());
            if (world == null) continue;

            ProtectedRegion region = WorldGuardUtil.getRegion(world, def.getRegion());
            if (region == null) continue;

            List<Player> inside = new ArrayList<>();
            for (Player p : world.getPlayers()) {
                if (WorldGuardUtil.contains(region, p.getLocation())) inside.add(p);
            }

            if (inside.size() == 1) {
                Player capturer = inside.get(0);
                ak.setCapturer(capturer.getUniqueId());
                ak.tickProgress();

                int prog = ak.getProgressSeconds();

                if (announceAt.contains(prog) && ak.getLastProgressBroadcast() != prog) {
                    ak.setLastProgressBroadcast(prog);
                    Bukkit.broadcastMessage(Msg.get("capturing")
                            .replace("{id}", def.getId())
                            .replace("{player}", capturer.getName())
                            .replace("{seconds}", String.valueOf(prog))
                            .replace("{needed}", String.valueOf(def.getCaptureSeconds())));
                }

                if (prog >= def.getCaptureSeconds()) {
                    handleWin(ak, capturer, world, region);
                    stop(def.getId(), false);
                }
            } else {
                if (inside.size() > 1 && contestedEvery > 0) {
                    int last = ak.getLastContestedBroadcastAtSecond();
                    if ((serverSecond - last) >= contestedEvery) {
                        ak.setLastContestedBroadcastAtSecond(serverSecond);
                        Bukkit.broadcastMessage(Msg.get("contested").replace("{id}", def.getId()));
                    }
                }
                ak.reset();
            }
        }
    }

    private void handleWin(ActiveKoth ak, Player winner, World world, ProtectedRegion region) {
        KothDef def = ak.getDef();
        Bukkit.broadcastMessage(Msg.get("won")
                .replace("{id}", def.getId())
                .replace("{player}", winner.getName()));

        LootTable table = getOrCreateLootTable(def.getLootTable());
        if (table.getEntries().isEmpty()) return;

        var dropLoc = WorldGuardUtil.centerLocation(world, region);
        int rolls = Math.max(1, def.getRollsPerWin());

        for (int i = 0; i < rolls; i++) {
            LootEntry rolled = table.roll();
            if (rolled == null) continue;

            int amt = table.randomAmount(rolled);
            ItemStack base = LootLoreUtil.stripEditorLore(rolled.getItem()).clone();
            base.setAmount(Math.min(amt, base.getMaxStackSize()));

            Item ent = world.dropItemNaturally(dropLoc, base);
            ent.setOwner(winner.getUniqueId());
        }
    }
}