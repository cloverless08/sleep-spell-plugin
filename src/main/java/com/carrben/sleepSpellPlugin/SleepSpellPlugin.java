package com.carrben.sleepSpellPlugin;

import com.carrben.sleepSpellPlugin.listeners.BedListener;
import com.carrben.sleepSpellPlugin.listeners.ChatListener;
import com.carrben.sleepSpellPlugin.listeners.ConnectionListener;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

public final class SleepSpellPlugin extends JavaPlugin implements Listener {

    private static final String PHRASE = "dasdasd aw";

    @Override
    public void onEnable() {

        // Plugin startup logic
        System.out.println("Sleep Spell Plugin Initialized");
        getServer().getPluginManager().registerEvents(new ConnectionListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new BedListener(), this);
        getServer().getPluginManager().registerEvents(this, this);


        for (World world : Bukkit.getWorlds()) {
            world.setGameRule(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101);
        }

    }

    // blocks vanilla sleep attempt
    @EventHandler
    public void onTimeSkip(TimeSkipEvent event) {
        if (event.getSkipReason() == TimeSkipEvent.SkipReason.NIGHT_SKIP) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        String text = PlainTextComponentSerializer.plainText()
                .serialize(event.message()).trim();
        if (!text.equalsIgnoreCase(PHRASE)) return;

        Player player = event.getPlayer();

        // Chat is async, so check state and change the world on the main thread
        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline() || !player.isSleeping()) return;
            skipNight(player.getWorld());
            Bukkit.broadcast(Component.text(player.getName() + " skipped the night."));
        });
    }


    private void skipNight(World world) {
        long time = world.getFullTime();
        long nextMorning = time + 24000L - (time % 24000L); // same math vanilla uses
        world.setFullTime(nextMorning);

        // Vanilla also clears rain and thunder when the night is skipped
        world.setStorm(false);
        world.setThundering(false);
    }

    @Override
    public @NotNull Path getDataPath() {
        return super.getDataPath();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
