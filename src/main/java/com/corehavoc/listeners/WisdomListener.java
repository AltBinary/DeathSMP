package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class WisdomListener implements Listener {
    private final CoreHavoc plugin;

    public WisdomListener(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMeleeHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        int level = plugin.items().wisdomLevel(player.getInventory().getItemInMainHand());
        if (level < 1 || !(event.getEntity() instanceof LivingEntity)) return;

        double multiplier = plugin.getConfig().getDouble("wisdom.damage-per-level", 0.25);
        event.setDamage(event.getDamage() * (1.0 + multiplier * level));

        int bonusXp = Math.max(0, plugin.getConfig().getInt("wisdom.bonus-xp-per-hit", 1));
        if (bonusXp > 0) {
            ExperienceOrb orb = player.getWorld().spawn(event.getEntity().getLocation(), ExperienceOrb.class);
            orb.setExperience(bonusXp);
        }
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        ItemStack weapon = killer.getInventory().getItemInMainHand();
        if (plugin.items().wisdomLevel(weapon) < 1) return;

        double chance = plugin.getConfig().getDouble("wisdom.heal-kill-chance", 0.15);
        if (Math.random() < Math.max(0, Math.min(1, chance))) {
            double amount = plugin.getConfig().getDouble("wisdom.heal-amount", 4.0);
            killer.setHealth(Math.min(killer.getMaxHealth(), killer.getHealth() + amount));
        }
    }
}
