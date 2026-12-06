package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import com.corehavoc.items.CoreItems;
import com.corehavoc.tasks.DeathCoreFlightTask;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Wither;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class ItemListener implements Listener {
    private final CoreHavoc plugin;

    public ItemListener(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (plugin.items().is(item, CoreItems.DEATH_CORE)) {
            event.setCancelled(true);
            if (player.getGameMode() == GameMode.SPECTATOR) return;

            item.setAmount(item.getAmount() - 1);
            int seconds = Math.max(1, plugin.getConfig().getInt("death-core.flight-seconds", 60));
            int resistance = Math.max(1, plugin.getConfig().getInt("death-core.resistance-seconds", 60));
            player.setAllowFlight(true);
            player.setFlying(true);
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,
                    resistance * 20, 0, true, true, true));
            new DeathCoreFlightTask(plugin, player.getUniqueId(), seconds).runTaskTimer(plugin, 20L, 20L);
            player.sendMessage("§cDeath Core activated. Flight expires in " + seconds + " seconds.");
            return;
        }

        if (plugin.items().is(item, CoreItems.REVIVE_TOTEM)) {
            event.setCancelled(true);
            if (!player.hasPermission("corehavoc.revive")) {
                player.sendMessage("§cYou do not have permission to use a Revive Totem.");
                return;
            }
            ReviveListener.openMenu(plugin, player);
        }
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EnderDragon || entity instanceof Wither || entity instanceof Warden)) return;

        double chance = plugin.getConfig().getDouble("death-core.drop-chance", 0.15);
        if (Math.random() < Math.max(0, Math.min(1, chance))) {
            event.getDrops().add(plugin.items().deathCore());
        }
    }
}
