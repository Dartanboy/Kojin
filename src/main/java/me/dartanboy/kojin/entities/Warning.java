package me.dartanboy.kojin.entities;

import java.util.UUID;

public class Warning {

    private final UUID playerUUID;
    private final UUID staffUUID;
    private final String reason;

    public Warning(UUID playerUUID, UUID staffUUID, String reason) {
        this.playerUUID = playerUUID;
        this.staffUUID = staffUUID;
        this.reason = reason;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public UUID getStaffUUID() {
        return staffUUID;
    }

    public String getReason() {
        return reason;
    }
}
