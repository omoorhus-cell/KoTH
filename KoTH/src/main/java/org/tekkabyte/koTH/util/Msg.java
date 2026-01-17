package org.tekkabyte.koTH.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.tekkabyte.koTH.KoTH;
import java.util.Map;

public final class Msg {

    private Msg() {}

    private static KoTH plugin() {
        return JavaPlugin.getPlugin(KoTH.class);
    }

    public static String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String get(String key) {
        KoTH pl = plugin();

        String prefix = pl.getConfig().getString("messages.prefix", "&6&lKOTH &8» &r");
        String raw = pl.getConfig().getString("messages." + key, "");

        raw = raw.replace("{prefix}", prefix);
        return color(raw);
    }

    public static void send(CommandSender to, String key) {
        to.sendMessage(get(key));
    }

    public static void send(CommandSender to, String key, Map<String, String> placeholders) {
        String msg = get(key);
        if (placeholders != null) {
            for (var e : placeholders.entrySet()) {
                msg = msg.replace("{" + e.getKey() + "}", e.getValue());
            }
        }
        to.sendMessage(msg);
    }
}