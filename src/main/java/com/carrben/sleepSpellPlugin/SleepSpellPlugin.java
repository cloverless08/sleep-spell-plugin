package com.carrben.sleepSpellPlugin;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SleepSpellPlugin extends JavaPlugin implements Listener {

    private static final String PHRASE = "dasdasd aw";
    private static final long FALLBACK_TICKS = 20L * 15; // 10 seconds

    // one timer per sleeping player
    private final Map<UUID, BukkitTask> fallbackTimers = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info("Sleep Spell Plugin Initialized");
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

    // starts a 10 second timer when someone gets into bed
    @EventHandler(ignoreCancelled = true)
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK) return;

        Player player = event.getPlayer();
        cancelTimer(player.getUniqueId());

        BukkitTask task = Bukkit.getScheduler().runTaskLater(this, () -> {
            fallbackTimers.remove(player.getUniqueId());
            if (!player.isOnline() || !player.isSleeping()) return;
            skipNight(player.getWorld());
            Bukkit.broadcast(Component.text("the gods are displeased..."));
        }, FALLBACK_TICKS);

        fallbackTimers.put(player.getUniqueId(), task);
    }

    @EventHandler
    public void onBedLeave(PlayerBedLeaveEvent event) {
        cancelTimer(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancelTimer(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        String text = PlainTextComponentSerializer.plainText()
                .serialize(event.message()).trim();
        if (!text.equalsIgnoreCase(PHRASE)) return;

        Player player = event.getPlayer();

        // chat is async, so check state and change the world on the main thread
        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline() || !player.isSleeping()) return;
            skipNight(player.getWorld());
            Bukkit.broadcast(Component.text(player.getName() + " appeased the gods"));
        });
    }

    private void cancelTimer(UUID id) {
        BukkitTask task = fallbackTimers.remove(id);
        if (task != null) task.cancel();
    }

    private void skipNight(World world) {
        fallbackTimers.values().forEach(BukkitTask::cancel);
        fallbackTimers.clear();

        long time = world.getFullTime();
        long nextMorning = time + 24000L - (time % 24000L); // same math vanilla uses
        world.setFullTime(nextMorning);

        // vanilla also clears rain and thunder when the night is skipped
        world.setStorm(false);
        world.setThundering(false);
    }

    @Override
    public @NotNull Path getDataPath() {
        return super.getDataPath();
    }

    @Override
    public void onDisable() {

    }
}