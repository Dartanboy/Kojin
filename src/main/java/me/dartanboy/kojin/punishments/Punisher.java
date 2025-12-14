package me.dartanboy.kojin.punishments;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

public class Punisher {

    private final Kojin plugin;

    public Punisher(Kojin plugin) {
        this.plugin = plugin;
    }

    public void unban(CommandSender source, OfflinePlayer target, String targetName) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player player) ? player.getUniqueId() : null;

        Optional<Punishment> activeBan = plugin.getPunishmentService().getActiveBan(uuid);
        Optional<Punishment> activeTempBan = plugin.getPunishmentService().getActiveTempBan(uuid);
        if (activeBan.isEmpty() && activeTempBan.isEmpty()) {
            source.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Not-Banned"))
                            .replace("<player>", targetName)
            );
            return;
        }

        activeBan.ifPresent(ban -> plugin.getPunishmentService().setPunishmentInactive(ban.getPunishmentId(), sourceUUID));
        activeTempBan.ifPresent(ban -> plugin.getPunishmentService().setPunishmentInactive(ban.getPunishmentId(), sourceUUID));

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Unban.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName);

        source.sendMessage(message);
    }

    public void ban(CommandSender source, OfflinePlayer target, String targetName, String reason) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        long expiry = -1;

        if (plugin.getPunishmentService().getActiveBan(uuid).isPresent()) {
            source.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Already-Banned"))
                    .replace("<player>", targetName));
            return;
        }

        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.BAN)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry);

        plugin.getPunishmentService().addPunishment(uuid, builder.build());

        if (target.isOnline() && target.getPlayer() != null) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Ban.Punished-Message"))
                    .replace("<reason>", reason);
            target.getPlayer().kickPlayer(message);
        }

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Ban.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName)
                .replace("<reason>", reason);
        source.sendMessage(message);
    }

    public void kick(CommandSender source, Player target, String reason) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        long expiry = System.currentTimeMillis();

        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.KICK)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry);

        plugin.getPunishmentService().addPunishment(uuid, builder.build());

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Kick.Punished-Message"))
                .replace("<reason>", reason);
        target.kickPlayer(message);

        String message2 = StringUtils.colorize(plugin.getConfig().getString("Settings.Kick.Punisher-Message"))
                .replace("<player>", target.getName())
                .replace("<reason>", reason);
        source.sendMessage(message2);
    }

    public void tempban(CommandSender source, OfflinePlayer target, String targetName, String reason, long durationMillis) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        long expiry = System.currentTimeMillis() + durationMillis;

        if (plugin.getPunishmentService().getActiveBan(uuid).isPresent() ||
                plugin.getPunishmentService().getActiveTempBan(uuid).isPresent()) {
            source.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Already-Banned"))
                    .replace("<player>", targetName));
            return;
        }

        Punishment punishment = new PunishmentBuilder()
                .type(PunishmentType.TEMP_BAN)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry)
                .build();

        plugin.getPunishmentService().addPunishment(uuid, punishment);

        if (target.isOnline() && target.getPlayer() != null) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Ban.Punished-Message"))
                    .replace("<reason>", reason)
                    .replace("<time>", punishment.getExpiryAsString());
            target.getPlayer().kickPlayer(message);
        }

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Ban.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName)
                .replace("<reason>", reason)
                .replace("<time>", punishment.getExpiryAsString());
        source.sendMessage(message);
    }

    public void unmute(CommandSender source, OfflinePlayer target, String targetName) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player player) ? player.getUniqueId() : null;

        Optional<Punishment> activeMute = plugin.getPunishmentService().getActiveMute(uuid);
        Optional<Punishment> activeTempMute = plugin.getPunishmentService().getActiveTempMute(uuid);
        if (activeMute.isEmpty() && activeTempMute.isEmpty()) {
            source.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Not-Muted"))
                            .replace("<player>", targetName)
            );
            return;
        }

        activeMute.ifPresent(ban -> plugin.getPunishmentService().setPunishmentInactive(ban.getPunishmentId(), sourceUUID));
        activeTempMute.ifPresent(ban -> plugin.getPunishmentService().setPunishmentInactive(ban.getPunishmentId(), sourceUUID));

        if (target.isOnline() && target.getPlayer() != null) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Unmute.Punished-Message"));
            target.getPlayer().sendMessage(message);
        }

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Unmute.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName);

        source.sendMessage(message);
    }

    public void mute(CommandSender source, OfflinePlayer target, String targetName, String reason) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        long expiry = -1;

        if (plugin.getPunishmentService().getActiveMute(uuid).isPresent()) {
            source.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Already-Muted"))
                    .replace("<player>", targetName));
            return;
        }

        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.MUTE)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry);

        plugin.getPunishmentService().addPunishment(uuid, builder.build());

        if (target.isOnline() && target.getPlayer() != null) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Mute.Punished-Message"))
                    .replace("<reason>", reason);
            target.getPlayer().sendMessage(message);
        }

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Mute.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName)
                .replace("<reason>", reason);
        source.sendMessage(message);
    }

    public void tempmute(CommandSender source, OfflinePlayer target, String targetName, String reason, long durationMillis) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        long expiry = System.currentTimeMillis() + durationMillis;

        if (plugin.getPunishmentService().getActiveMute(uuid).isPresent() ||
                plugin.getPunishmentService().getActiveTempMute(uuid).isPresent()) {
            source.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Already-Muted"))
                    .replace("<player>", targetName));
            return;
        }

        Punishment punishment = new PunishmentBuilder()
                .type(PunishmentType.TEMP_MUTE)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry)
                .build();

        plugin.getPunishmentService().addPunishment(uuid, punishment);

        if (target.isOnline() && target.getPlayer() != null) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Mute.Punished-Message"))
                    .replace("<reason>", reason)
                    .replace("<time>", punishment.getExpiryAsString());
            target.getPlayer().sendMessage(message);
        }

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.Temp-Mute.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName)
                .replace("<reason>", reason)
                .replace("<time>", punishment.getExpiryAsString());
        source.sendMessage(message);
    }

    public void banip(CommandSender source, Player target, String reason) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player staff) ? staff.getUniqueId() : null;
        String ip = target.getAddress().getAddress().getHostAddress();
        long expiry = -1;

        if (!plugin.getPunishmentService().isIPBanned(ip)) {
            plugin.getPunishmentService().banIP(ip, reason);
        }

        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.IP_BAN)
                .player(uuid)
                .punisher(sourceUUID)
                .reason(reason)
                .expiresAt(expiry)
                .ip(ip);

        plugin.getPunishmentService().addPunishment(uuid, builder.build());

        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.IP-Ban.Punished-Message"))
                .replace("<reason>", reason);
        target.kickPlayer(message);

        String message2 = StringUtils.colorize(plugin.getConfig().getString("Settings.IP-Ban.Punisher-Message"))
                .replace("<player>", target.getName())
                .replace("<ip>", ip)
                .replace("<reason>", reason);
        source.sendMessage(message2);
    }

    public void unbanip(CommandSender source, OfflinePlayer target, String targetName) {
        UUID uuid = target.getUniqueId();
        UUID sourceUUID = (source instanceof Player player) ? player.getUniqueId() : null;

        Optional<Punishment> activeIPBan = plugin.getPunishmentService().getActiveIPBan(uuid);
        if (activeIPBan.isEmpty()) {
            source.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Not-IP-Banned"))
                            .replace("<player>", targetName)
            );
            return;
        }

        activeIPBan.ifPresent(ban -> {
            plugin.getPunishmentService().setPunishmentInactive(ban.getPunishmentId(), sourceUUID);
            plugin.getPunishmentService().unbanIP(ban.getIP());
        });


        String message = StringUtils.colorize(plugin.getConfig().getString("Settings.IP-Unban.Punisher-Message"))
                .replace("<player>", target.getName() != null ? target.getName() : targetName)
                .replace("<ip>", activeIPBan.get().getIP());

        source.sendMessage(message);
    }

}
