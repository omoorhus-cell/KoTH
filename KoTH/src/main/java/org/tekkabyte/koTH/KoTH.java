package org.tekkabyte.koTH;

import org.bukkit.plugin.java.JavaPlugin;
import org.tekkabyte.koTH.commands.NextKothCommand;
import org.tekkabyte.koTH.koth.AutoKothScheduler;
import org.tekkabyte.koTH.listeners.LootEditorListener;
import org.tekkabyte.koTH.managers.ChatInputManager;
import org.tekkabyte.koTH.managers.KothManager;
import org.tekkabyte.koTH.storage.LootDatabase;
import org.tekkabyte.koTH.storage.LootRepository;
import org.tekkabyte.koTH.commands.KothCommand;

public class KoTH extends JavaPlugin {

    private KothManager kothManager;
    private ChatInputManager chatInputManager;
    private AutoKothScheduler autoKoth;
    private LootDatabase lootDatabase;
    private LootRepository lootRepository;
    private static KoTH instance;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.lootDatabase = new LootDatabase(this);
        lootDatabase.init();
        this.lootRepository = new LootRepository(lootDatabase);

        this.chatInputManager = new ChatInputManager(this);
        this.kothManager = new KothManager(this);

        kothManager.reloadAll();
        if (getConfig().getBoolean("auto-koth.enabled", false)) {
            autoKoth = new AutoKothScheduler(this, kothManager);
            autoKoth.start();
        }
        getServer().getPluginManager().registerEvents(chatInputManager, this);
        getServer().getPluginManager().registerEvents(new LootEditorListener(this), this);
        getCommand("koth").setExecutor(new KothCommand(this));
        getCommand("nextkoth").setExecutor(new NextKothCommand(this));
        getServer().getScheduler().runTaskTimer(this, () -> kothManager.tick(), 20L, 20L);
    }


    public AutoKothScheduler getAutoKoth() { return autoKoth; }
    public KothManager getKothManager() { return kothManager; }
    public ChatInputManager getChatInputManager() { return chatInputManager; }
    public LootRepository getLootRepository() { return lootRepository; }
    public static KoTH getInstance() { return instance; }
}