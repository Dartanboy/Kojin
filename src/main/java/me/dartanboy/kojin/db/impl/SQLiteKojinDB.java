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

public class SQLiteKojinDB implements KojinDB {

    private final Kojin plugin;

    public SQLiteKojinDB(Kojin plugin) {
        this.plugin = plugin;

        setup();
    }

    private void setup() {
        try (Connection connection = getConnection()) {
            assert connection != null;

            try(Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS punishments (
                    punishment_id TEXT PRIMARY KEY,
                    player_uuid TEXT NOT NULL,
                    type TEXT NOT NULL,
                    punisher_uuid TEXT,
                    revoker_uuid TEXT,
                    reason TEXT NOT NULL,
                    ip TEXT,
                    created_at INTEGER NOT NULL,
                    expires_at INTEGER NOT NULL,
                    active INTEGER NOT NULL
                )
            """);

                stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ip_bans (
                    ip TEXT PRIMARY KEY,
                    reason TEXT NOT NULL
                )
            """);
            }
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to connect create tables in SQLite Database!");
            Bukkit.getLogger().severe(e.toString());
        }
    }

    private Connection getConnection() {
        final String DB_URL = "jdbc:sqlite:" + plugin.getDataFolder().getAbsolutePath() + "/kojin.db";

        Connection connection;

        try {
            connection = DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            Bukkit.getLogger().severe("Kojin failed to connect to SQLite Database!");
            Bukkit.getLogger().severe(e.toString());
            return null;
        }

        return connection;
    }

    @Override
    public List<Punishment> getPunishments(UUID playerUUID) {
        List<Punishment> list = new ArrayList<>();
        try(Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM punishments WHERE player_uuid = ?"
            )) {
                ps.setString(1, playerUUID.toString());
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(fromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public void addPunishment(UUID playerUUID, Punishment punishment) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement("""
            INSERT INTO punishments (
                punishment_id, player_uuid, type, punisher_uuid,
                revoker_uuid, reason, ip, created_at, expires_at, active
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """)) {
                ps.setString(1, punishment.getPunishmentId().toString());
                ps.setString(2, playerUUID.toString());
                ps.setString(3, punishment.getPunishmentType().toString());
                ps.setString(4, punishment.getPunisherUUID() != null ? punishment.getPunisherUUID().toString() : null);
                ps.setString(5, punishment.getRevokerUUID() != null ? punishment.getRevokerUUID().toString() : null);
                ps.setString(6, punishment.getReason());
                ps.setString(7, punishment.getIP());
                ps.setLong(8, punishment.getCreatedAt());
                ps.setLong(9, punishment.getExpiryTime());
                ps.setInt(10, punishment.isActive() ? 1 : 0);

                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean isBanned(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT 1 FROM ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                return ps.executeQuery().next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public String getBanReason(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT reason FROM ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getString("reason");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return plugin.getConfig().getString("Settings.Default-Reason");
    }

    @Override
    public void banIp(String ip, String reason) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement("""
            INSERT INTO ip_bans (ip, reason)
            VALUES (?, ?)
            ON CONFLICT(ip) DO UPDATE SET reason = excluded.reason
        """)) {
                ps.setString(1, ip);
                ps.setString(2, reason);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void unbanIp(String ip) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM ip_bans WHERE ip = ?"
            )) {
                ps.setString(1, ip);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Punishment> getIPBans(String ip) {
        List<Punishment> list = new ArrayList<>();

        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM punishments WHERE ip = ? AND type = ?"
            )) {
                ps.setString(1, ip);
                ps.setString(2, PunishmentType.IP_BAN.toString());

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    list.add(fromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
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
            e.printStackTrace();
        }
    }

    @Override
    public void deletePunishment(UUID punishmentId) {
        try (Connection connection = getConnection()) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM punishments WHERE punishment_id = ?"
            )) {
                ps.setString(1, punishmentId.toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Punishment fromResultSet(ResultSet rs) throws SQLException {
        PunishmentBuilder builder = new PunishmentBuilder()
                .type(PunishmentType.valueOf(rs.getString("type")))
                .player(UUID.fromString(rs.getString("player_uuid")))
                .punisher(
                        rs.getString("punisher_uuid") != null
                                ? UUID.fromString(rs.getString("punisher_uuid"))
                                : null
                )
                .revoker(
                        rs.getString("revoker_uuid") != null
                                ? UUID.fromString(rs.getString("revoker_uuid"))
                                : null
                )
                .reason(rs.getString("reason"))
                .createdAt(rs.getLong("created_at"))
                .expiresAt(rs.getLong("expires_at"))
                .id(UUID.fromString(rs.getString("punishment_id")))
                .active(rs.getInt("active") == 1);

        String ip = rs.getString("ip");
        if (ip != null && !ip.isEmpty() && !ip.isBlank()) {
            builder.ip(ip);
        }

        return builder.build();
    }

}
