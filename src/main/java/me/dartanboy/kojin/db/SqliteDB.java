package me.dartanboy.kojin.db;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.entities.Warning;

import java.io.File;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SqliteDB implements KojinDB{

    private final Kojin plugin;
    private Connection connection;

    private static final String CREATE_PLAYERS_TABLE = "CREATE TABLE IF NOT EXISTS players (" +
            "playerName varchar(32) not null, " +
            "playerUuid varchar(36) not null, " +
            "PRIMARY KEY(playerUuid));";

    private static final String CREATE_WARNINGS_TABLE = "CREATE TABLE IF NOT EXISTS warnings (" +
            "playerUuid varchar(36) not null, " +
            "staffUuid varchar(36) not null, " +
            "warningMessage varchar(256) not null);";

    private static final String SELECT_PLAYER_BY_NAME = "SELECT * FROM players WHERE " +
            "playerName = ?;";

    private static final String SELECT_PLAYER_BY_UUID = "SELECT * FROM players WHERE " +
            "playerUuid = ?;";

    private static final String UPDATE_PLAYER_NAME = "UPDATE players " +
            "SET playerName = ? WHERE playerUuid = ?;";

    private static final String INSERT_PLAYER = "INSERT INTO players VALUES (" +
            "?, ?);";

    private static final String INSERT_WARNING = "INSERT INTO warnings VALUES (" +
            "?, ?, ?);";

    private static final String SELECT_WARNINGS_BY_PLAYER_UUID = "SELECT * FROM " +
            "warnings WHERE playerUuid = ?;";

    private void createDatabase() {
        File dbPath = new File(plugin.getDataFolder(), "kojin.db");
        if (!dbPath.exists()){
            try {
                dbPath.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to load SQLite Database!");
            }
        }
    }

    private void establishConnection() throws ClassNotFoundException, SQLException {
        File dbPath = new File(plugin.getDataFolder(), "kojin.db");
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }

    private Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                establishConnection();
            } catch(ClassNotFoundException e) {
                plugin.getLogger().severe("Failed to connect to SQLite Database - " +
                        "You probably need to install the JDBC SQLite Library. " +
                        "Add it to the /lib folder!");
            }
        }
        return connection;
    }

    private void createTables() {
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(CREATE_PLAYERS_TABLE)) {
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create tables in SQLite Database!");
        }

        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(CREATE_WARNINGS_TABLE)) {
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create tables in SQLite Database!");
        }
    }

    private void init() throws SQLException, ClassNotFoundException {
        createDatabase();
        establishConnection();
        createTables();
    }

    public SqliteDB(Kojin plugin) {
        this.plugin = plugin;
        try {
            init();
        } catch (SQLException | ClassNotFoundException e) {
            plugin.getLogger().severe("Failed to connect to SQLite Database - " +
                    "You probably need to install the JDBC SQLite Library. " +
                    "Add it to the /lib folder!");
        }
    }

    @Override
    public boolean playerExists(String playerName) {
        boolean found = false;
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(SELECT_PLAYER_BY_NAME)) {
                stmt.setString(1, playerName);
                ResultSet rs = stmt.executeQuery();
                found = rs.next();
                rs.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load a player from the SQLite Database!");
        }
        return found;
    }

    @Override
    public boolean playerWithUUIDExists(UUID playerUUID) {
        boolean found = false;
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(SELECT_PLAYER_BY_UUID)) {
                stmt.setString(1, playerUUID.toString());
                ResultSet rs = stmt.executeQuery();
                found = rs.next();
                rs.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load a player from the SQLite Database!");
        }
        return found;
    }

    @Override
    public boolean updateOrCreatePlayer(UUID playerUUID, String playerName) {
        if(playerWithUUIDExists(playerUUID)) {
            try(Connection dbConnection = getConnection()){
                try (PreparedStatement stmt = dbConnection.prepareStatement(UPDATE_PLAYER_NAME)) {
                    stmt.setString(1, playerName);
                    stmt.setString(2, playerUUID.toString());
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to update a player in the SQLite Database!");
            }
            return false;
        } else {
            try(Connection dbConnection = getConnection()){
                try (PreparedStatement stmt = dbConnection.prepareStatement(INSERT_PLAYER)) {
                    stmt.setString(1, playerName);
                    stmt.setString(2, playerUUID.toString());
                    stmt.executeUpdate();
                }
            } catch (SQLException e) {
                plugin.getLogger().severe("Failed to insert a player in the SQLite Database!");
            }
            return true;
        }
    }

    @Override
    public UUID getUniqueIdFromName(String playerName) {
        UUID playerUUID = null;
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(SELECT_PLAYER_BY_NAME)) {
                stmt.setString(1, playerName);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    playerUUID = UUID.fromString(rs.getString("playerUuid"));
                }
                rs.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load a player from the SQLite Database!");
        }
        return playerUUID;
    }

    @Override
    public String getNameFromUniqueId(UUID playerUUID) {
        String playerName = null;
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(SELECT_PLAYER_BY_UUID)) {
                stmt.setString(1, playerUUID.toString());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    playerName = rs.getString("playerName");
                }
                rs.close();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load a player from the SQLite Database!");
        }
        return playerName;
    }

    @Override
    public List<Warning> getWarnings(UUID playerUUID) {
        List<Warning> warnings = new ArrayList<>();
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection
                    .prepareStatement(SELECT_WARNINGS_BY_PLAYER_UUID)) {
                stmt.setString(1, playerUUID.toString());
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Warning warning = new Warning(playerUUID,
                            "null".equalsIgnoreCase(rs.getString("staffUuid")) ?
                                null : UUID.fromString(rs.getString("staffUuid")),
                            rs.getString("warningMessage"));
                    warnings.add(warning);
                }
                rs.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            plugin.getLogger().severe("Failed to load warnings from the SQLite Database!");
        }
        return warnings;
    }

    @Override
    public void addWarning(UUID playerUUID, UUID staffUUID, String warning) {
        try(Connection dbConnection = getConnection()){
            try (PreparedStatement stmt = dbConnection.prepareStatement(INSERT_WARNING)) {
                stmt.setString(1, playerUUID.toString());
                stmt.setString(2, staffUUID == null ?
                        "null" : staffUUID.toString());
                stmt.setString(3, warning);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to add a warning to the SQLite Database!");
        }
    }
}
