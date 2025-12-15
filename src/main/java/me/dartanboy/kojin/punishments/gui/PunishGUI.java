package me.dartanboy.kojin.punishments.gui;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.utils.ItemUtils;
import me.dartanboy.kojin.utils.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class PunishGUI {
    private static final Kojin plugin = JavaPlugin.getPlugin(Kojin.class);

    public static Inventory createPunishGUI(String targetName) {
        PunishGUIHolder holder = new PunishGUIHolder(
                StringUtils.colorize(plugin.getConfig().getString("Settings.Punish-GUI.Title")
                        .replace("<player>", targetName))
        );

        Inventory inv = holder.getInventory();

        ItemStack placeholder = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, placeholder.clone());
        }

        ItemStack labelItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Punishment-Label-Item");
        inv.setItem(0, labelItem);
        ItemStack banIPItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Ban-IP-Item");
        inv.setItem(9, banIPItem);
        ItemStack muteItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Mute-Item");
        inv.setItem(10, muteItem);
        ItemStack banItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Ban-Item");
        inv.setItem(18, banItem);
        ItemStack tempMuteItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Temp-Mute-Item");
        inv.setItem(19, tempMuteItem);
        ItemStack tempBanItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Temp-Ban-Item");
        inv.setItem(27, tempBanItem);
        ItemStack kickItem = ItemUtils.createFromConfig(plugin.getConfig(), "Settings.Punish-GUI.Kick-Item");
        inv.setItem(28, kickItem);

        return inv;
    }

}
