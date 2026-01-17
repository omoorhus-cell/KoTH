package org.tekkabyte.koTH.managers;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.tekkabyte.koTH.KoTH;
import org.tekkabyte.koTH.util.Msg;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class ChatInputManager implements Listener {

    private final KoTH plugin;
    private final Map<UUID, Consumer<String>> awaiting = new HashMap<>();

    public ChatInputManager(KoTH plugin) {
        this.plugin = plugin;
    }

    public void await(Player p, Consumer<String> handler) {
        awaiting.put(p.getUniqueId(), handler);
        p.sendMessage(Msg.color("&7Type values like: &emin max weight &7(example: &e1 3 10&7). Type &ccancel &7to cancel."));
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        Consumer<String> handler = awaiting.get(p.getUniqueId());
        if (handler == null) return;

        e.setCancelled(true);
        String msg = e.getMessage().trim();
        if (msg.equalsIgnoreCase("cancel")) {
            awaiting.remove(p.getUniqueId());
            p.sendMessage(Msg.color("&cCancelled."));
            return;
        }

        awaiting.remove(p.getUniqueId());
        plugin.getServer().getScheduler().runTask(plugin, () -> handler.accept(msg));
    }
}
