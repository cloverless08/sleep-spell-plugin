package com.carrben.sleepSpellPlugin;

import com.carrben.sleepSpellPlugin.listeners.BedListener;
import com.carrben.sleepSpellPlugin.listeners.ChatListener;
import com.carrben.sleepSpellPlugin.listeners.ConnectionListener;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

public final class SleepSpellPlugin extends JavaPlugin {

    @Override
    public void onEnable() {

        // Plugin startup logic
        System.out.println("Sleep Spell Plugin Initialized");
        getServer().getPluginManager().registerEvents(new ConnectionListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new BedListener(), this);


        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101);
        }

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
