package com.corehavoc.tasks;

import com.corehavoc.CoreHavoc;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Locale;
import java.util.UUID;

public final class DeathCoreFlightTask extends BukkitRunnable {
    private final CoreHavoc plugin;
    private final UUID playerId;
    private int remainingSeconds;

    public DeathCoreFlightTask(CoreHavoc plugin, UUID playerId, int seconds) {
        this.plugin = plugin;
        this.playerId = playerId;
        this.remainingSeconds = seconds;
    }

    @Override
    public void run() {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline() || !player.getAllowFlight()) {
            cancel();
            return;
        }

        String particleName = plugin.getConfig().getString("death-core.particle", "END_ROD");
        Particle particle;
        try {
            particle = Particle.valueOf(particleName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            particle = Particle.END_ROD;
        }
        player.getWorld().spawnParticle(particle, player.getLocation().add(0, 0.2, 0),
                4, 0.25, 0.15, 0.25, 0.01);

        if (remainingSeconds == 10) {
            player.sendMessage("§eYour Death Core flight expires in 10 seconds!");
        }

        remainingSeconds--;
        if (remainingSeconds <= 0) {
            endFlight(player);
            cancel();
        }
    }

    private void endFlight(Player player) {
        player.setFlying(false);
        player.setAllowFlight(false);
        int slowFall = Math.max(0,
                plugin.getConfig().getInt("death-core.slow-falling-seconds-after-flight", 5));
        if (slowFall > 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING,
                    slowFall * 20, 0, true, true, true));
        }
        player.sendMessage("§cDeath Core flight has ended.");
    }

    public static void cancelForCombat(CoreHavoc plugin, Player player) {
        if (!player.getAllowFlight()) return;
        player.setFlying(false);
        player.setAllowFlight(false);
        int slowFall = Math.max(0,
                plugin.getConfig().getInt("death-core.slow-falling-seconds-after-flight", 5));
        if (slowFall > 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING,
                    slowFall * 20, 0, true, true, true));
        }
        player.sendMessage("§cYour Death Core flight ended because you entered combat.");
    }
}
