package com.corehavoc.items;

import com.corehavoc.CoreHavoc;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class CoreItems {
    public static final String DEATH_CORE = "death_core";
    public static final String WISDOM_TOME = "wisdom_tome";
    public static final String REVIVE_TOTEM = "revive_totem";
    public static final String SOUL_SHARD = "soul_shard";

    private final CoreHavoc plugin;

    public CoreItems(CoreHavoc plugin) {
        this.plugin = plugin;
    }

    public ItemStack deathCore() {
        return tagged(Material.NETHER_STAR, DEATH_CORE, "§cDeath Core",
                List.of("§7Right-click to gain temporary flight.", "§8Consumed on use."));
    }

    public ItemStack wisdomTome(int level) {
        int clamped = Math.max(1, Math.min(3, level));
        return tagged(Material.ENCHANTED_BOOK, WISDOM_TOME, "§dTome of w1sdom",
                List.of("§7Apply to a sword in an anvil.", "§dLevel " + roman(clamped)));
    }

    public ItemStack reviveTotem() {
        return tagged(Material.TOTEM_OF_UNDYING, REVIVE_TOTEM, "§5Revive Totem",
                List.of("§7Right-click to choose a spectator to revive."));
    }

    public ItemStack soulShard() {
        return tagged(Material.AMETHYST_SHARD, SOUL_SHARD, "§bSoul Shard",
                List.of("§7A remnant of a fallen creature."));
    }

    private ItemStack tagged(Material material, String id, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        meta.getPersistentDataContainer().set(plugin.itemKey(), PersistentDataType.STRING, id);
        stack.setItemMeta(meta);
        return stack;
    }

    public boolean is(ItemStack stack, String id) {
        if (stack == null || !stack.hasItemMeta()) return false;
        return id.equals(stack.getItemMeta().getPersistentDataContainer()
                .get(plugin.itemKey(), PersistentDataType.STRING));
    }

    public int wisdomLevel(ItemStack stack) {
        if (stack == null || !stack.hasItemMeta()) return 0;
        Integer value = stack.getItemMeta().getPersistentDataContainer()
                .get(plugin.wisdomLevelKey(), PersistentDataType.INTEGER);
        return value == null ? 0 : value;
    }

    public void setWisdomLevel(ItemStack stack, int level) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;
        int clamped = Math.max(1, Math.min(3, level));
        meta.getPersistentDataContainer().set(plugin.wisdomLevelKey(),
                PersistentDataType.INTEGER, clamped);
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(line -> line.startsWith("§d✦ w1sdom"));
        lore.add("§d✦ w1sdom " + roman(clamped));
        meta.setLore(lore);
        stack.setItemMeta(meta);
    }

    public static String roman(int number) {
        return switch (number) {
            case 1 -> "I";
            case 2 -> "II";
            default -> "III";
        };
    }

    public void registerRecipes() {
        if (!plugin.getConfig().getBoolean("revive.recipe.enabled", true)) return;

        Material keyMaterial = Material.matchMaterial(
                plugin.getConfig().getString("revive.recipe.key-material", "EMERALD"));
        if (keyMaterial == null || keyMaterial.isAir()) keyMaterial = Material.EMERALD;

        NamespacedKey recipeKey = new NamespacedKey(plugin, "revive_totem");
        Bukkit.removeRecipe(recipeKey);

        ShapedRecipe recipe = new ShapedRecipe(recipeKey, reviveTotem());
        recipe.shape("SAS", "ATA", "SAS");
        recipe.setIngredient('S', Material.AMETHYST_SHARD);
        recipe.setIngredient('A', Material.AIR);
        recipe.setIngredient('T', keyMaterial);
        Bukkit.addRecipe(recipe);
    }
}
