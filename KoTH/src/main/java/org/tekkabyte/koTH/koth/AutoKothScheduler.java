package org.tekkabyte.koTH.koth;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.tekkabyte.koTH.managers.KothManager;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AutoKothScheduler {

    private final JavaPlugin plugin;
    private final KothManager manager;
    private final List<String> rotation;
    private final ZoneId zone;

    private int index = 0;
    private BukkitTask task;

    public AutoKothScheduler(JavaPlugin plugin, KothManager manager) {
        this.plugin = plugin;
        this.manager = manager;

        this.rotation = plugin.getConfig().getStringList("auto-koth.rotation");

        String tz = plugin.getConfig().getString("auto-koth.timezone", "SYSTEM");
        this.zone = tz.equalsIgnoreCase("SYSTEM")
                ? ZoneId.systemDefault()
                : ZoneId.of(tz);
    }

    public void start() {
        if (rotation.isEmpty()) return;

        scheduleNext();
    }

    private void scheduleNext() {
        long delayTicks = secondsUntilNextHour() * 20L;

        task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            startNextKoth();
            scheduleNext();
        }, delayTicks);
    }

    private void startNextKoth() {
        if (rotation.isEmpty()) return;

        String id = rotation.get(index);
        index = (index + 1) % rotation.size();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (manager.getDef(id) != null) {
                manager.start(id);
            }
        });
    }

    private long secondsUntilNextHour() {
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime nextHour = now.plusHours(1).withMinute(0).withSecond(0);
        return Duration.between(now, nextHour).getSeconds();
    }

    public String getNextId() {
        return rotation.isEmpty() ? null : rotation.get(index);
    }

    public ZonedDateTime getNextTime() {
        ZonedDateTime now = ZonedDateTime.now(zone);
        return now.plusHours(1).withMinute(0).withSecond(0);
    }

    public String formatTime(ZonedDateTime time) {
        return time.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public String timeUntil() {
        Duration d = Duration.between(ZonedDateTime.now(zone), getNextTime());
        long min = d.toMinutes();
        long sec = d.getSeconds() % 60;
        return min + "m " + sec + "s";
    }
}