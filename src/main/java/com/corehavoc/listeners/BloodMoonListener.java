package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class BloodMoonListener implements Listener {
    private final CoreHavoc plugin;
    private final NamespacedKey activeDayKey;

    public BloodMoonListener(CoreHavoc plugin) {
        this.plugin = plugin;
        this.activeDayKey = new NamespacedKey(plugin, "blood_moon_day");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (!plugin.getConfig().getBoolean("blood-moon.enabled", true)) return;
        if (isBloodMoon(event.getPlayer().getWorld())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("§4The Blood Moon prevents you from sleeping!");
        }
    }

    @EventHandler
    public void onMobSpawn(EntitySpawnEvent event) {
        if (!plugin.getConfig().getBoolean("blood-moon.enabled", true)) return;
        if (!(event.getEntity() instanceof Monster monster)) return;
        if (!isBloodMoon(monster.getWorld())) return;

        int speed = Math.max(0, plugin.getConfig().getInt("blood-moon.mob-speed-amplifier", 0));
        int strength = Math.max(0, plugin.getConfig().getInt("blood-moon.mob-strength-amplifier", 0));
        monster.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 60 * 5, speed));
        monster.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 60 * 5, strength));
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof LivingEntity) || event.getEntity() instanceof Player) return;
        double chance = plugin.getConfig().getDouble("blood-moon.soul-shard-drop-chance", 0.08);
        if (Math.random() < Math.max(0, Math.min(1, chance))) {
            event.getDrops().add(plugin.items().soulShard());
        }
    }

    private boolean isBloodMoon(org.bukkit.World world) {
        return world.getPersistentDataContainer().has(activeDayKey)
                && world.getTime() >= 13000 && world.getTime() <= 23000;
    }
}
