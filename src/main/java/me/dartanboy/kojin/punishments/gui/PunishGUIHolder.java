package me.dartanboy.kojin.punishments.gui;

import me.dartanboy.kojin.punishments.PunishmentType;
import me.dartanboy.kojin.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class PunishGUIHolder implements InventoryHolder {
    private final Inventory inv;

    private PunishmentType punishmentType;

    public PunishGUIHolder(String title) {
        inv = Bukkit.createInventory(
                this,
                54,
                title
        );
    }

    public PunishmentType getPunishmentType() {
        return punishmentType;
    }

    public void setPunishmentType(PunishmentType punishmentType) {
        this.punishmentType = punishmentType;
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }
}
