package com.corehavoc.listeners;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public class HardCoreListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        ItemStack[] inventory = player.getInventory().getContents();

        // Check if player has a Soul Anchor
        for (int i = 0; i < inventory.length; i++) {
            ItemStack item = inventory[i];
            if (isSoulAnchor(item)) {
                // Consume 1 Soul Anchor
                if (item.getAmount() > 1) {
                    item.setAmount(item.getAmount() - 1);
                } else {
                    player.getInventory().setItem(i, new ItemStack(Material.AIR));
                }

                // Prevent items from dropping and cancel spectator mode
                event.setKeepInventory(true);
                event.getDrops().clear();

                // Trigger Soul Anchor rescue effects
                player.setGameMode(GameMode.SURVIVAL);
                Location loc = player.getLocation().add(0, 15, 0); // Teleport up 15 blocks
                player.teleport(loc);
                
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 200, 0));
                player.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0));
                
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_TOTEM_USE, 1.0f, 0.5f);
                player.sendMessage(ChatColor.DARK_AQUA + "Your " + ChatColor.BOLD + "Soul Anchor" + ChatColor.DARK_AQUA + " shattered, saving you from the abyss!");
                return;
            }
        }

        // If no Soul Anchor, apply default Hardcore Spectator Mode
        player.getServer().getScheduler().runTaskLater(org.bukkit.plugin.java.JavaPlugin.getPlugin(com.prizmnodes.corehavoc.CoreHavoc.class), () -> {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(ChatColor.RED + "You have fallen! You are now locked in Spectator Mode.");
        }, 5L);
    }

    private boolean isSoulAnchor(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasLore()) return false;
        List<String> lore = item.getItemMeta().getLore();
        return lore.toString().contains("Soul Anchor");
    }
}