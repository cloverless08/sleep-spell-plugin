package com.carrben.sleepSpellPlugin;

import com.carrben.sleepSpellPlugin.listeners.ConnectionListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class SleepSpellPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        System.out.println("Sleep Spell Plugin Initialized");
        getServer().getPluginManager().registerEvents(new ConnectionListener(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
