package me.dartanboy.kojin.punishments;

import java.util.UUID;

public class PunishmentBuilder {
    public PunishmentType type;
    public UUID playerUUID;
    public UUID punisherUUID;
    public String ipAddress;
    public String reason;
    public long createdAt = System.currentTimeMillis();
    public long expiryTime = -1;
    public UUID punishmentId = UUID.randomUUID();
    public boolean active = true;
    public UUID revokerUUID = null;

    public PunishmentBuilder type(PunishmentType type) {
        this.type = type;
        return this;
    }

    public PunishmentBuilder player(UUID uuid) {
        this.playerUUID = uuid;
        return this;
    }

    public PunishmentBuilder punisher(UUID uuid) {
        this.punisherUUID = uuid;
        return this;
    }

    public PunishmentBuilder ip(String ip) {
        this.ipAddress = ip;
        return this;
    }

    public PunishmentBuilder reason(String reason) {
        this.reason = reason;
        return this;
    }

    public PunishmentBuilder expiresAt(long time) {
        this.expiryTime = time;
        return this;
    }

    public PunishmentBuilder createdAt(long time) {
        this.createdAt = time;
        return this;
    }

    public PunishmentBuilder id(UUID id) {
        this.punishmentId = id;
        return this;
    }

    public PunishmentBuilder revoker(UUID revokerUUID) {
        this.revokerUUID = revokerUUID;
        return this;
    }

    public PunishmentBuilder active(boolean active) {
        this.active = active;
        return this;
    }

    public Punishment build() {
        return new Punishment(this);
    }
}
