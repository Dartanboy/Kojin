package me.dartanboy.kojin.punishments;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.db.KojinDB;
import org.bukkit.Bukkit;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class PunishmentService {

    private final Map<UUID, List<Punishment>> pendingPunishments = new ConcurrentHashMap<>();
    private final Kojin plugin;
    private final KojinDB kojinDB;

    public PunishmentService(Kojin plugin, KojinDB kojinDB) {
        this.plugin = plugin;
        this.kojinDB = kojinDB;
    }

    public List<Punishment> getPunishments(UUID uuid) {
        List<Punishment> result = new ArrayList<>();

        result.addAll(
                kojinDB.getPunishments(uuid).stream()
                        .filter(Punishment::isActive)
                        .toList()
        );

        result.addAll(
                pendingPunishments.getOrDefault(uuid, List.of()).stream()
                        .filter(Punishment::isActive)
                        .toList()
        );

        return result;
    }

    public Optional<Punishment> getActiveIPBan(UUID uuid) {
        return getPunishments(uuid).stream()
                .filter(p -> !p.isExpired())
                .filter(p -> p.getPunishmentType() == PunishmentType.IP_BAN)
                .findFirst();
    }

    public Optional<Punishment> getActiveBan(UUID uuid) {
        return getPunishments(uuid).stream()
                .filter(p -> !p.isExpired())
                .filter(p -> p.getPunishmentType() == PunishmentType.BAN)
                .findFirst();
    }

    public Optional<Punishment> getActiveTempBan(UUID uuid) {
        return getPunishments(uuid).stream()
                .filter(p -> !p.isExpired())
                .filter(p -> p.getPunishmentType() == PunishmentType.TEMP_BAN)
                .findFirst();
    }

    public Optional<Punishment> getActiveMute(UUID uuid) {
        return getPunishments(uuid).stream()
                .filter(p -> !p.isExpired())
                .filter(p -> p.getPunishmentType() == PunishmentType.MUTE)
                .findFirst();
    }

    public Optional<Punishment> getActiveTempMute(UUID uuid) {
        return getPunishments(uuid).stream()
                .filter(p -> !p.isExpired())
                .filter(p -> p.getPunishmentType() == PunishmentType.TEMP_MUTE)
                .findFirst();
    }

    public void addPunishment(UUID uuid, Punishment punishment) {
        pendingPunishments
                .computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>())
                .add(punishment);

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            kojinDB.addPunishment(uuid, punishment);

            List<Punishment> list = pendingPunishments.get(uuid);
            if (list != null) {
                list.remove(punishment);
                if (list.isEmpty()) {
                    pendingPunishments.remove(uuid);
                }
            }
        });
    }

    public void setPunishmentInactive(UUID punishmentId, UUID revokerUUID) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> kojinDB.setPunishmentInactive(punishmentId, revokerUUID));
    }

    public boolean isIPBanned(String ip) {
        return kojinDB.isBanned(ip);
    }

    public String getIPBanReason(String ip) {
        return kojinDB.getBanReason(ip);
    }

    public void banIP(String ip, String reason) {
        kojinDB.banIp(ip, reason);
    }

    public void unbanIP(String ip) {
        kojinDB.unbanIp(ip);
    }

    public List<Punishment> getPunishmentHistory(UUID uuid) {
        List<Punishment> history = new ArrayList<>();

        history.addAll(kojinDB.getPunishments(uuid));

        history.addAll(
                pendingPunishments.getOrDefault(uuid, List.of())
        );
        history.sort(Comparator.comparingLong(Punishment::getCreatedAt).reversed());

        return history;
    }


}
