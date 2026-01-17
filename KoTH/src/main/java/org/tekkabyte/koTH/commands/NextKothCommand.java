package org.tekkabyte.koTH.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.tekkabyte.koTH.KoTH;
import org.tekkabyte.koTH.koth.AutoKothScheduler;
import org.tekkabyte.koTH.util.Msg;

public class NextKothCommand implements CommandExecutor {

    private final KoTH plugin;

    public NextKothCommand(KoTH plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        AutoKothScheduler auto = plugin.getAutoKoth();
        if (auto == null) {
            Msg.send(sender, "nextkoth-none");
            return true;
        }

        Msg.send(sender, "nextkoth", java.util.Map.of(
                "id", auto.getNextId(),
                "time", auto.formatTime(auto.getNextTime()),
                "in", auto.timeUntil()
        ));
        return true;
    }
}