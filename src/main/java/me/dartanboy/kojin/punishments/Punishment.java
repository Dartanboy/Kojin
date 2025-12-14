package me.dartanboy.kojin.punishments;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Date;
import java.util.UUID;

public class Punishment {

    private final PunishmentType punishmentType;
    private final UUID playerUUID;
    // null for console
    private final UUID punisherUUID;
    private final UUID punishmentId;
    // null for everything except IP bans
    private final String ipAddress;
    private final String reason;
    private final long createdAt;
    private final long expiryTime;
    private boolean active;
    private UUID revokerUUID;
    private final Kojin plugin = JavaPlugin.getPlugin(Kojin.class);

    Punishment(PunishmentBuilder builder) {
        this.punishmentType = builder.type;
        this.playerUUID = builder.playerUUID;
        this.punisherUUID = builder.punisherUUID;
        this.ipAddress = builder.ipAddress;
        this.reason = builder.reason;
        this.createdAt = builder.createdAt;
        this.expiryTime = builder.expiryTime;
        this.punishmentId = builder.punishmentId;
        this.active = builder.active;
    }

    public PunishmentType getPunishmentType() {
        return punishmentType;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public UUID getPunisherUUID() {
        return punisherUUID;
    }

    public String getReason() {
        return reason;
    }

    public long getExpiryTime() {
        return expiryTime;
    }

    public String getExpiryAsString() {
        if (expiryTime == -1) {
            return "Permanent";
        }

        return new Date(expiryTime).toString();
    }

    public boolean isPermanent() {
        return expiryTime == -1;
    }

    public UUID getPunishmentId() {
        return punishmentId;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }

    public String getIP() {
        return ipAddress;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public boolean isExpired() {
        return expiryTime != -1 && System.currentTimeMillis() >= expiryTime;
    }

    public UUID getRevokerUUID() {
        return revokerUUID;
    }

    public void setRevokerUUID(UUID revokerUUID) {
        this.revokerUUID = revokerUUID;
    }

    @Override
    public String toString() {
        String status;

        if (!isActive()) {
            status = "REVOKED";
        } else if (isExpired()) {
            status = "EXPIRED";
        } else {
            status = "ACTIVE";
        }

        String expiry = getExpiryAsString();

        String punisher;

        if (getPunisherUUID() == null) {
            punisher = "Console";
        } else {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(getPunisherUUID());
            punisher = offlinePlayer.getName();
        }

        String revoker = "None";

        if (!isActive()) {
            if (getRevokerUUID() == null) {
                revoker = "Console";
            } else {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(getPunisherUUID());
                revoker = offlinePlayer.getName();
            }
        }

        if (status.equalsIgnoreCase("EXPIRED")) {
            return StringUtils.colorize(plugin.getConfig().getString("Settings.History-Format-Expired"))
                    .replace("<type>", getPunishmentType().toString())
                    .replace("<status>", status)
                    .replace("<reason>", getReason())
                    .replace("<created>", new Date(getCreatedAt()).toString())
                    .replace("<expiry>", expiry)
                    .replace("<punisher>", punisher == null ? "Unknown" : punisher);
        } else if (status.equalsIgnoreCase("REVOKED")) {
            return StringUtils.colorize(plugin.getConfig().getString("Settings.History-Format-Revoked"))
                    .replace("<type>", getPunishmentType().toString())
                    .replace("<status>", status)
                    .replace("<reason>", getReason())
                    .replace("<created>", new Date(getCreatedAt()).toString())
                    .replace("<expiry>", expiry)
                    .replace("<punisher>", punisher == null ? "Unknown" : punisher)
                    .replace("<revoker>", revoker == null ? "Unknown" : revoker);
        } else {
            return StringUtils.colorize(plugin.getConfig().getString("Settings.History-Format-Active"))
                    .replace("<type>", getPunishmentType().toString())
                    .replace("<status>", status)
                    .replace("<reason>", getReason())
                    .replace("<created>", new Date(getCreatedAt()).toString())
                    .replace("<expiry>", expiry)
                    .replace("<punisher>", punisher == null ? "Unknown" : punisher);
        }
    }
}
