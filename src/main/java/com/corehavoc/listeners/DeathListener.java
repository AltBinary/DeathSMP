package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class DeathListener implements Listener {
    private final CoreHavoc plugin;

    public DeathListener(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Location location = player.getLocation();
        String message = plugin.getConfig().getString("death.broadcast", "");
        message = message.replace("%player%", player.getName())
                .replace("%x%", String.valueOf(location.getBlockX()))
                .replace("%y%", String.valueOf(location.getBlockY()))
                .replace("%z%", String.valueOf(location.getBlockZ()))
                .replace("%world%", location.getWorld().getName());

        if (!message.isBlank()) {
            plugin.getServer().broadcastMessage(ChatColor.translateAlternateColorCodes('&', message));
        }

        if (plugin.getConfig().getBoolean("death.spectator-mode", true)) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) player.setGameMode(GameMode.SPECTATOR);
            });
        }
    }
}
