package com.carrben.sleepSpellPlugin.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class ConnectionListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        player.sendMessage("Herro. It me");

        String playerName = player.getName();
        System.out.println(playerName);

//        if (playerName.equals("_NoLeafClover")) {
//            player.sendMessage("Herro. It me");
//            System.out.println(playerName);
//            System.out.println("yes bro");
//        }
    }

    public void onSleep(PlayerBedEnterEvent event) {

    }

}