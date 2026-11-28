package com.carrben.sleepSpellPlugin.listeners;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerBedLeaveEvent;

public class BedListener implements Listener {

    boolean playerInBed = false;

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent event) {
        // Check if the player will actually succeed in entering the bed
        if (event.useBed() == Event.Result.DENY ||
                (event.useBed() == Event.Result.DEFAULT && event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK)) {
            return;
        }

        Player player = event.getPlayer();
        Block bed = event.getBed();
        playerInBed = true;
//        while (playerInBed == true) {
//            player.sendMessage("sleepy boy");
//        }
    }

    @EventHandler
    public void onBedLeave(PlayerBedLeaveEvent event) {
        Player player = event.getPlayer();
        Block bed = event.getBed();

        playerInBed = false;
        player.sendMessage("You left a bed at " + bed.getLocation());
    }
}