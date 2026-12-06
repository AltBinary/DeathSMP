package com.corehavoc.commands;

import com.corehavoc.CoreHavoc;
import com.corehavoc.listeners.ReviveListener;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public final class CoreHavocCommand implements CommandExecutor {
    private final CoreHavoc plugin;

    public CoreHavocCommand(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§cUsage: /corehavoc <give|revive|reload>");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "give" -> give(sender, args);
            case "revive" -> revive(sender, args);
            case "reload" -> reload(sender);
            default -> sender.sendMessage("§cUsage: /corehavoc <give|revive|reload>");
        }
        return true;
    }

    private void give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("corehavoc.admin")) {
            sender.sendMessage("§cYou do not have permission.");
            return;
        }
        if (args.length != 3) {
            sender.sendMessage("§cUsage: /corehavoc give <core|wisdom|totem> <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            sender.sendMessage("§cThat player is not online.");
            return;
        }

        ItemStack item = switch (args[1].toLowerCase(Locale.ROOT)) {
            case "core" -> plugin.items().deathCore();
            case "wisdom" -> plugin.items().wisdomTome(1);
            case "totem" -> plugin.items().reviveTotem();
            default -> null;
        };
        if (item == null) {
            sender.sendMessage("§cItem must be core, wisdom, or totem.");
            return;
        }

        target.getInventory().addItem(item).values()
                .forEach(leftover -> target.getWorld().dropItemNaturally(target.getLocation(), leftover));
        sender.sendMessage("§aGave " + args[1] + " to " + target.getName() + ".");
    }

    private void revive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("corehavoc.admin")) {
            sender.sendMessage("§cYou do not have permission.");
            return;
        }
        if (args.length != 2) {
            sender.sendMessage("§cUsage: /corehavoc revive <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cThat player is not online.");
            return;
        }

        ReviveListener listener = new ReviveListener(plugin);
        if (!listener.reviveByName(target)) {
            sender.sendMessage("§cThat player is not a spectator.");
            return;
        }
        sender.sendMessage("§aRevived " + target.getName() + ".");
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("corehavoc.admin")) {
            sender.sendMessage("§cYou do not have permission.");
            return;
        }
        plugin.reloadConfig();
        plugin.items().registerRecipes();
        sender.sendMessage("§aCoreHavoc configuration reloaded.");
    }
}
