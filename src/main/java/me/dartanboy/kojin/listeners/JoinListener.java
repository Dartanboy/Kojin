package me.dartanboy.kojin.listeners;

import me.dartanboy.kojin.Kojin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final Kojin plugin;

    public JoinListener(Kojin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getDatabase().updateOrCreatePlayer(player.getUniqueId(), player.getName());
    }
}
