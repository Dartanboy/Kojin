package me.dartanboy.kojin.db;

import me.dartanboy.kojin.entities.Warning;

import java.util.List;
import java.util.UUID;

public interface KojinDB {

    public boolean playerExists(String playerName);

    public boolean playerWithUUIDExists(UUID playerUUID);

    public boolean updateOrCreatePlayer(UUID playerUUID, String playerName);

    public UUID getUniqueIdFromName(String playerName);

    public String getNameFromUniqueId(UUID uuid);

    public List<Warning> getWarnings(UUID playerUUID);

    public void addWarning(UUID playerUUID, UUID staffUUID, String warning);

}
