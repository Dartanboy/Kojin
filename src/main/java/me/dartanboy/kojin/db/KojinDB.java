package me.dartanboy.kojin.db;

import java.util.List;
import java.util.UUID;

public interface KojinDB {

    public boolean playerExists(String playerName);

    public boolean playerWithUUIDExists(UUID playerUUID);

    public boolean updateOrCreatePlayer(UUID playerUUID, String playerName);

    public UUID getUniqueIdFromName(String playerName);

    public List<String> getWarnings(UUID playerUUID);

    public void addWarning(UUID playerUUID, String warning);

}
