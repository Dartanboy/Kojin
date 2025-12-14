package me.dartanboy.kojin.db.impl;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.db.KojinDB;
import me.dartanboy.kojin.punishments.Punishment;
import me.dartanboy.kojin.punishments.PunishmentBuilder;
import me.dartanboy.kojin.punishments.PunishmentType;
import org.bukkit.Bukkit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SQLKojinDB implements KojinDB {

    private final Kojin plugin;

    public SQLKojinDB(Kojin plugin) {
        this.plugin = plugin;
        setup();
    }

    private void setup() {
        try (Connection connection = getConnection()) {
            if (connection == null) return;

            try (Statement stmt = connection.createStatement()) {

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS kojin_punishments (
                        punishment_id VARCHAR(36) PRIMARY KEY,
                        player_uuid VARCHAR(36) NOT NULL,
                        type VARCHAR(32) NOT NULL,
                        punisher_uuid VARCHAR(36),
                        revoker_uuid VARCHAR(36),
                        reason TEXT NOT NULL,
                        ip VARCHAR(45),
                        created_at BIGINT NOT NULL,
                        expires_at BIGINT NOT NULL,
                        active TINYINT(1) NOT NULL
                    )
                """);

                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS kojin_ip_bans (
                        ip VARCHAR(45) PRIMARY KEY,
                        reason TEXT NOT NULL
                    )
                """);
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to create MySQL tables!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    private Connection getConnection() {
        String address = plugin.getConfig().getString("Storage.SQL-Info.Address");
        String port = plugin.getConfig().getString("Storage.SQL-Info.Port");
        String db = plugin.getConfig().getString("Storage.SQL-Info.Database");
        String user = plugin.getConfig().getString("Storage.SQL-Info.Username");
        String pass = plugin.getConfig().getString("Storage.SQL-Info.Password");

        final String DB_URL = "jdbc:mysql://" + address + ":" + port + "/" + db + "?characterEncoding=utf8";

        Connection connection;

        try {
            connection = DriverManager.getConnection(DB_URL, user, pass);
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to connect to SQL Database!");
            Bukkit.getLogger().severe(e.toString());
            return null;
        }

        return connection;
    }

    @Override
    public List<Punishment> getPunishments(UUID playerUUID) {
        List<Punishment> list = new ArrayList<>();

        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM kojin_punishments WHERE player_uuid = ?"
            )) {
                ps.setString(1, playerUUID.toString());
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(fromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to get punishments from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }

        return list;
    }

    @Override
    public void addPunishment(UUID playerUUID, Punishment punishment) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO kojin_punishments (
                    punishment_id, player_uuid, type, punisher_uuid,
                    revoker_uuid, reason, ip, created_at, expires_at, active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """)) {

                ps.setString(1, punishment.getPunishmentId().toString());
                ps.setString(2, playerUUID.toString());
                ps.setString(3, punishment.getPunishmentType().name());
                ps.setString(4, punishment.getPunisherUUID() != null ? punishment.getPunisherUUID().toString() : null);
                ps.setString(5, punishment.getRevokerUUID() != null ? punishment.getRevokerUUID().toString() : null);
                ps.setString(6, punishment.getReason());
                ps.setString(7, punishment.getIP());
                ps.setLong(8, punishment.getCreatedAt());
                ps.setLong(9, punishment.getExpiryTime());
                ps.setBoolean(10, punishment.isActive());

                ps.executeUpdate();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to add punishment to SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    @Override
    public boolean isBanned(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT 1 FROM kojin_ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                return ps.executeQuery().next();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to get IP Ban from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
            return false;
        }
    }

    @Override
    public String getBanReason(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT reason FROM kojin_ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getString("reason");
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to get reason for IP Ban from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
        return plugin.getConfig().getString("Settings.Default-Reason");
    }

    @Override
    public void banIp(String ip, String reason) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement("""
                INSERT INTO kojin_ip_bans (ip, reason)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE reason = VALUES(reason)
            """)) {
                ps.setString(1, ip);
                ps.setString(2, reason);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to ban an IP in the SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    @Override
    public void unbanIp(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM kojin_ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to unban an IP from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    @Override
    public List<Punishment> getIPBans(String ip) {
        List<Punishment> list = new ArrayList<>();

        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM kojin_punishments WHERE ip = ? AND type = ?"
            )) {
                ps.setString(1, ip);
                ps.setString(2, PunishmentType.IP_BAN.name());

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    list.add(fromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to get IP Bans from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }

        return list;
    }

    @Override
    public void setPunishmentInactive(UUID punishmentId, UUID revokerUUID) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement("""
                UPDATE punishments
                SET active = 0, revoker_uuid = ?
                WHERE punishment_id = ?
            """)) {
                ps.setString(1, revokerUUID != null ? revokerUUID.toString() : null);
                ps.setString(2, punishmentId.toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to revoke a punishment in SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    @Override
    public void deletePunishment(UUID punishmentId) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM kojin_punishments WHERE punishment_id = ?"
            )) {
                ps.setString(1, punishmentId.toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to delete a punishment from SQL Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    private Punishment fromResultSet(ResultSet rs) throws SQLException {
        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.valueOf(rs.getString("type")))
                .player(UUID.fromString(rs.getString("player_uuid")))
                .punisher(rs.getString("punisher_uuid") != null
                        ? UUID.fromString(rs.getString("punisher_uuid"))
                        : null)
                .revoker(rs.getString("revoker_uuid") != null
                        ? UUID.fromString(rs.getString("revoker_uuid"))
                        : null)
                .reason(rs.getString("reason"))
                .createdAt(rs.getLong("created_at"))
                .expiresAt(rs.getLong("expires_at"))
                .id(UUID.fromString(rs.getString("punishment_id")))
                .active(rs.getBoolean("active"));

        String ip = rs.getString("ip");
        if (ip != null && !ip.isBlank()) {
            builder.ip(ip);
        }

        return builder.build();
    }
}
