package me.dartanboy.kojin.db;

import me.dartanboy.kojin.punishments.Punishment;

import java.util.List;
import java.util.UUID;

public interface KojinDB {

    List<Punishment> getPunishments(UUID playerUUID);

    void addPunishment(UUID playerUUID, Punishment punishment);

    boolean isBanned(String ip);

    String getBanReason(String ip);

    void banIp(String ip, String reason);

    void unbanIp(String ip);

    void setPunishmentInactive(UUID punishmentId, UUID revokerUUID);

    void deletePunishment(UUID punishmentId);

    void registerIp(UUID playerUUID, String ip);

    List<String> getIps(UUID playerUUID);
}
