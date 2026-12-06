package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import com.corehavoc.tasks.DeathCoreFlightTask;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class CombatListener implements Listener {
    private final CoreHavoc plugin;

    public CombatListener(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDamaged(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("death-core.pvp-disables-flight", true)) return;
        if (!(event.getEntity() instanceof Player victim)) return;

        Player attacker = null;
        if (event.getDamager() instanceof Player player) attacker = player;
        else if (event.getDamager() instanceof Projectile projectile
                && projectile.getShooter() instanceof Player player) attacker = player;

        if (attacker != null) {
            DeathCoreFlightTask.cancelForCombat(plugin, attacker);
            DeathCoreFlightTask.cancelForCombat(plugin, victim);
        }
    }
}
