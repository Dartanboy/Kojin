package me.dartanboy.kojin.utils;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemUtils {

    public static ItemStack createFromConfig(FileConfiguration config, String itemPath) {
        Material type = Material.valueOf(config.getString(itemPath + ".Type"));
        String name = StringUtils.colorize(config.getString(itemPath + ".Name"));

        ItemStack itemStack = new ItemStack(type);
        ItemMeta itemMeta = itemStack.getItemMeta();
        assert itemMeta != null;

        itemMeta.setDisplayName(name);
        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }

}
