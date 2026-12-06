package com.corehavoc.listeners;

import com.corehavoc.CoreHavoc;
import com.corehavoc.items.CoreItems;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public final class ReviveListener implements Listener {
    private final CoreHavoc plugin;

    public ReviveListener(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    public static void openMenu(CoreHavoc plugin, Player viewer) {
        var dead = Bukkit.getOnlinePlayers().stream()
                .filter(p -> p.getGameMode() == GameMode.SPECTATOR)
                .toList();

        if (dead.isEmpty()) {
            viewer.sendMessage("§7There are no online spectators to revive.");
            return;
        }

        MenuHolder holder = new MenuHolder();
        String title = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("revive.gui-title", "&5Choose a soul to revive"));
        Inventory inventory = Bukkit.createInventory(holder, 54, title);
        holder.inventory = inventory;

        int slot = 0;
        for (Player target : dead) {
            if (slot >= inventory.getSize()) break;
            ItemStack icon = new ItemStack(Material.PLAYER_HEAD);
            ItemMeta meta = icon.getItemMeta();
            if (meta instanceof SkullMeta skullMeta) {
                skullMeta.setOwningPlayer(target);
            }
            meta.setDisplayName("§c" + target.getName());
            meta.setLore(java.util.List.of("§7Click to revive this player."));
            meta.getPersistentDataContainer().set(plugin.reviveMenuKey(),
                    PersistentDataType.STRING, target.getUniqueId().toString());
            icon.setItemMeta(meta);
            inventory.setItem(slot++, icon);
        }
        viewer.openInventory(inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player viewer)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String id = clicked.getItemMeta().getPersistentDataContainer()
                .get(plugin.reviveMenuKey(), PersistentDataType.STRING);
        if (id == null) return;

        Player target;
        try {
            target = Bukkit.getPlayer(UUID.fromString(id));
        } catch (IllegalArgumentException ex) {
            viewer.sendMessage("§cThat player could not be found.");
            return;
        }

        if (target == null || target.getGameMode() != GameMode.SPECTATOR) {
            viewer.sendMessage("§cThat player is no longer available to revive.");
            viewer.closeInventory();
            return;
        }

        if (!consumeTotem(viewer)) {
            viewer.sendMessage("§cYou need a Revive Totem to do that.");
            viewer.closeInventory();
            return;
        }

        revive(target);
        viewer.sendMessage("§aYou revived §f" + target.getName() + "§a.");
        target.sendMessage("§aYou have been revived by §f" + viewer.getName() + "§a!");
        viewer.closeInventory();
    }

    public boolean reviveByName(Player target) {
        if (target.getGameMode() != GameMode.SPECTATOR) return false;
        revive(target);
        return true;
    }

    private boolean consumeTotem(Player player) {
        for (ItemStack stack : player.getInventory().getContents()) {
            if (plugin.items().is(stack, CoreItems.REVIVE_TOTEM)) {
                if (stack.getAmount() <= 1) player.getInventory().remove(stack);
                else stack.setAmount(stack.getAmount() - 1);
                return true;
            }
        }
        return false;
    }

    private void revive(Player target) {
        var location = target.getLocation();
        target.setGameMode(GameMode.SURVIVAL);
        target.teleport(location);
        target.setHealth(target.getMaxHealth());
        target.setFoodLevel(20);
        target.setSaturation(5.0f);
        target.setFireTicks(0);
    }

    private static final class MenuHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
