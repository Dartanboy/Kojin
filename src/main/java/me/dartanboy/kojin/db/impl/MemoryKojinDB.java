package me.dartanboy.kojin.db.impl;

import me.dartanboy.kojin.db.KojinDB;
import me.dartanboy.kojin.punishments.Punishment;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class MemoryKojinDB implements KojinDB {
    private final Map<UUID, List<Punishment>> punishments = new ConcurrentHashMap<>();
    private final Map<UUID, List<String>> ipMap = new ConcurrentHashMap<>();
    private final Set<String> bannedIps = ConcurrentHashMap.newKeySet();
    private final Map<String, String> ipBanReasons = new ConcurrentHashMap<>();

    @Override
    public List<Punishment> getPunishments(UUID playerUUID) {
        return Collections.unmodifiableList(
                punishments.getOrDefault(playerUUID, Collections.emptyList())
        );
    }

    @Override
    public void addPunishment(UUID playerUUID, Punishment punishment) {
        punishments
                .computeIfAbsent(playerUUID, k -> new CopyOnWriteArrayList<>())
                .add(punishment);
    }

    @Override
    public boolean isBanned(String ip) {
        return bannedIps.contains(ip);
    }

    @Override
    public String getBanReason(String ip) {
        return ipBanReasons.getOrDefault(ip, "No Reason Specified");
    }

    @Override
    public void banIp(String ip, String reason) {
        bannedIps.add(ip);
        ipBanReasons.put(ip, reason);
    }

    @Override
    public void unbanIp(String ip) {
        bannedIps.remove(ip);
        ipBanReasons.remove(ip);
    }

    @Override
    public void setPunishmentInactive(UUID punishmentId, UUID revokerUUID) {
        for (List<Punishment> list : punishments.values()) {
            for (Punishment punishment : list) {
                if (punishment.getPunishmentId().equals(punishmentId)) {
                    punishment.setActive(false);
                    punishment.setRevokerUUID(revokerUUID);
                    return;
                }
            }
        }
    }

    @Override
    public void deletePunishment(UUID punishmentId) {
        for (List<Punishment> list : punishments.values()) {
            list.removeIf(p -> p.getPunishmentId().equals(punishmentId));
        }
    }

    @Override
    public void registerIp(UUID playerUUID, String ip) {
        List<String> list = ipMap.computeIfAbsent(playerUUID, k -> new CopyOnWriteArrayList<>());
        if (!list.contains(ip)) {
            list.add(ip);
        }
    }

    @Override
    public List<String> getIps(UUID playerUUID) {
        return Collections.unmodifiableList(
                ipMap.getOrDefault(playerUUID, Collections.emptyList())
        );
    }
}
