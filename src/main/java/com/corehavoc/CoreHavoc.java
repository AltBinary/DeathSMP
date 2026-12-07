package com.corehavoc;

import com.corehavoc.commands.CoreHavocCommand;
import com.corehavoc.items.CoreItems;
import com.corehavoc.listeners.BloodMoonListener;
import com.corehavoc.listeners.CombatListener;
import com.corehavoc.listeners.DeathListener;
import com.corehavoc.listeners.ItemListener;
import com.corehavoc.listeners.ReviveListener;
import com.corehavoc.listeners.WisdomListener;
import com.corehavoc.tasks.BloodMoonTask;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class CoreHavoc extends JavaPlugin {
    private NamespacedKey itemKey;
    private NamespacedKey wisdomLevelKey;
    private NamespacedKey shardKey;
    private NamespacedKey reviveMenuKey;
    private CoreItems coreItems;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        itemKey = new NamespacedKey(this, "corehavoc_item");
        wisdomLevelKey = new NamespacedKey(this, "w1sdom_level");
        shardKey = new NamespacedKey(this, "soul_shard");
        reviveMenuKey = new NamespacedKey(this, "revive_menu");

        coreItems = new CoreItems(this);

        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new ItemListener(this), this);
        getServer().getPluginManager().registerEvents(new CombatListener(this), this);
        getServer().getPluginManager().registerEvents(new WisdomListener(this), this);
        getServer().getPluginManager().registerEvents(new ReviveListener(this), this);
        getServer().getPluginManager().registerEvents(new BloodMoonListener(this), this);
        getServer().getPluginManager().registerEvents(new HardCoreListener(), this);

        getCommand("corehavoc").setExecutor(new CoreHavocCommand(this));
        new BloodMoonTask(this).runTaskTimer(this, 20L, 20L);

        coreItems.registerRecipes();
        getLogger().info("CoreHavoc enabled.");
    }

    public NamespacedKey itemKey() {
        return itemKey;
    }

    public NamespacedKey wisdomLevelKey() {
        return wisdomLevelKey;
    }

    public NamespacedKey shardKey() {
        return shardKey;
    }

    public NamespacedKey reviveMenuKey() {
        return reviveMenuKey;
    }

    public CoreItems items() {
        return coreItems;
    }
}
