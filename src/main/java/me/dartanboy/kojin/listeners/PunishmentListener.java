package me.dartanboy.kojin.listeners;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.punishments.Punishment;
import me.dartanboy.kojin.utils.StringUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.Optional;
import java.util.UUID;

public class PunishmentListener implements Listener {
    private final Kojin plugin;

    public PunishmentListener(Kojin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        UUID uuid = event.getUniqueId();

        // Don't allow players who have been IP banned to join even if they are on a new IP
        // New IPs are not automatically blocked, however, mainly to keep unbanip simple.
        Optional<Punishment> activeIPBan = plugin.getPunishmentService().getActiveIPBan(uuid);
        if (activeIPBan.isPresent()) {
            Punishment ban = activeIPBan.get();
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_BANNED);
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.IP-Ban.Punished-Message"))
                    .replace("<reason>", ban.getReason());
            event.setKickMessage(message);
            return;
        }

        // Don't allow players who are banned to join
        Optional<Punishment> activeBan = plugin.getPunishmentService().getActiveBan(uuid);
        if (activeBan.isPresent()) {
            Punishment ban = activeBan.get();
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_BANNED);
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Ban.Punished-Message"))
                    .replace("<reason>", ban.getReason());
            event.setKickMessage(message);
            return;
        }

        // Don't allow players who are temp banned to join
        Optional<Punishment> activeTempBan = plugin.getPunishmentService().getActiveTempBan(uuid);
        activeTempBan.ifPresent(ban -> {
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_BANNED);
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Ban.Punished-Message"))
                    .replace("<reason>", ban.getReason())
                    .replace("<time>", ban.getExpiryAsString());
            event.setKickMessage(message);
        });

        // Don't allow players to connect from a banned IP
        String ip = event.getAddress().getHostAddress();
        if (plugin.getPunishmentService().isIPBanned(ip)) {
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_BANNED);
            String reason = plugin.getPunishmentService().getIPBanReason(ip);
            String message = StringUtils.colorize(
                    plugin.getConfig().getString("Settings.IP-Ban.Punished-Message")
            ).replace("<reason>", reason);

            event.setKickMessage(message);
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        // Don't allow players who are muted to chat
        Optional<Punishment> activeMute = plugin.getPunishmentService().getActiveMute(uuid);
        if (activeMute.isPresent()) {
            event.setCancelled(true);
            Punishment mute = activeMute.get();
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Mute.Punished-Message"))
                    .replace("<reason>", mute.getReason());
            player.sendMessage(message);
            return;
        }

        // Don't allow players who are temp muted to chat
        Optional<Punishment> activeTempMute = plugin.getPunishmentService().getActiveTempMute(uuid);
        activeTempMute.ifPresent(mute -> {
            event.setCancelled(true);
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Mute.Punished-Message"))
                    .replace("<reason>", mute.getReason())
                    .replace("<time>", mute.getExpiryAsString());
            player.sendMessage(message);
        });
    }
}
