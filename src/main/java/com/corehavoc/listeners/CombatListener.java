package com.prizmnodes.corehavoc.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class CombatListener implements Listener {

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player attacker = (Player) event.getDamager();
        ItemStack weapon = attacker.getInventory().getItemInMainHand();

        if (!weapon.hasItemMeta() || !weapon.getItemMeta().hasLore()) return;
        List<String> lore = weapon.getItemMeta().getLore();
        String loreString = lore.toString();

        // Handle 'w1sdom' enchantment multiplier
        if (loreString.contains("w1sdom")) {
            event.setDamage(event.getDamage() * 1.25); // 25% damage boost
            attacker.giveExp(1);
        }

        // Handle 'Vampiric' custom weapon perk
        if (loreString.contains("Vampiric")) {
            double damageDealt = event.getFinalDamage();
            double healAmount = damageDealt * 0.15; // Heals 15% of damage dealt
            
            double currentHealth = attacker.getHealth();
            double maxHealth = attacker.getMaxHealth();
            
            if (currentHealth + healAmount <= maxHealth) {
                attacker.setHealth(currentHealth + healAmount);
            } else {
                attacker.setHealth(maxHealth);
            }
        }
    }
}