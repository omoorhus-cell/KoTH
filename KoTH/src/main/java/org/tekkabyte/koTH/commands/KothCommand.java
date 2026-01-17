package org.tekkabyte.koTH.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.tekkabyte.koTH.KoTH;
import org.tekkabyte.koTH.loot.LootEditorGUI;
import org.tekkabyte.koTH.loot.LootTable;
import org.tekkabyte.koTH.managers.KothManager;
import org.tekkabyte.koTH.util.Msg;

import java.util.Locale;

public class KothCommand implements CommandExecutor {

    private final KoTH plugin;

    public KothCommand(KoTH plugin) {
        this.plugin = plugin;
    }

    private boolean admin(CommandSender s) {
        if (s.hasPermission("multikoth.admin")) return true;
        Msg.send(s, "no-permission");
        return false;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Msg.color("&e/koth start <id>"));
            sender.sendMessage(Msg.color("&e/koth stop <id>"));
            sender.sendMessage(Msg.color("&e/koth loot <tableId> &7(opens GUI)"));
            sender.sendMessage(Msg.color("&e/koth reload"));
            sender.sendMessage(Msg.color("&e/koth list"));
            return true;
        }

        KothManager km = plugin.getKothManager();

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> {
                sender.sendMessage(Msg.color("&6KOTHs: &e" + String.join(", ", km.getDefs().keySet())));
                sender.sendMessage(Msg.color("&6LootTables: &e" + String.join(", ", km.getLootTables().keySet())));
                return true;
            }
            case "reload" -> {
                if (!admin(sender)) return true;
                plugin.reloadConfig();
                km.reloadAll();
                sender.sendMessage(Msg.color("&aReloaded."));
                return true;
            }
            case "start" -> {
                if (!admin(sender)) return true;
                if (args.length < 2) {
                    sender.sendMessage(Msg.color("&cUsage: /koth start <id>"));
                    return true;
                }
                String id = args[1];
                if (km.getDef(id) == null) {
                    sender.sendMessage(Msg.color("&cUnknown koth: &e" + id));
                    return true;
                }
                km.start(id);
                return true;
            }
            case "stop" -> {
                if (!admin(sender)) return true;
                if (args.length < 2) {
                    sender.sendMessage(Msg.color("&cUsage: /koth stop <id>"));
                    return true;
                }
                km.stop(args[1], true);
                return true;
            }
            case "loot" -> {
                if (!admin(sender)) return true;
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(Msg.color("&cPlayer only."));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(Msg.color("&cUsage: /koth loot <tableId>"));
                    return true;
                }
                String tableId = args[1];
                LootTable t = km.getOrCreateLootTable(tableId);
                p.openInventory(LootEditorGUI.create(t));
                return true;
            }
        }

        sender.sendMessage(Msg.color("&cUnknown subcommand."));
        return true;
    }
}
