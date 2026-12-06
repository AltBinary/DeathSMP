package com.corehavoc.tasks;

import com.corehavoc.CoreHavoc;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

public final class BloodMoonTask extends BukkitRunnable {
    private final CoreHavoc plugin;
    private final NamespacedKey activeDayKey;
    private final NamespacedKey lastDayKey;

    public BloodMoonTask(CoreHavoc plugin) {
        this.plugin = plugin;
        this.activeDayKey = new NamespacedKey(plugin, "blood_moon_day");
        this.lastDayKey = new NamespacedKey(plugin, "last_blood_moon_day");
    }

    @Override
    public void run() {
        if (!plugin.getConfig().getBoolean("blood-moon.enabled", true)) return;

        int every = Math.max(1, plugin.getConfig().getInt("blood-moon.every-nights", 5));
        for (World world : plugin.getServer().getWorlds()) {
            long day = world.getFullTime() / 24000L;
            long time = world.getTime();

            if (time < 1000 && world.getPersistentDataContainer().has(activeDayKey)) {
                world.getPersistentDataContainer().remove(activeDayKey);
            }

            if (time >= 13000 && time <= 23000
                    && Math.floorMod(day + 1, every) == 0) {
                Long lastDay = world.getPersistentDataContainer().get(lastDayKey, PersistentDataType.LONG);
                if (lastDay == null || lastDay != day) {
                    world.getPersistentDataContainer().set(activeDayKey, PersistentDataType.LONG, day);
                    world.getPersistentDataContainer().set(lastDayKey, PersistentDataType.LONG, day);
                    String message = ChatColor.translateAlternateColorCodes('&',
                            "&4&lA Blood Moon rises over " + world.getName() + "!");
                    plugin.getServer().broadcastMessage(message);
                }
            }
        }
    }
}
