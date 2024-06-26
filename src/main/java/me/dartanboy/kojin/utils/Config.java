package me.dartanboy.kojin.utils;

import me.dartanboy.kojin.Kojin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class Config {

    private static Kojin plugin;

    public static void init() {
        plugin = JavaPlugin.getPlugin(Kojin.class);
    }

    public static boolean getToggle(String toggle) {
        return plugin.getConfig().getBoolean("Toggles." + toggle);
    }

    public static String getMessage(String messageName) {
        return StringUtils.colorize(plugin.getConfig().getString("Messages." + messageName));
    }

    public static List<String> getMultiLineMessage(String messageName) {
        List<String> messages = new ArrayList<>();
        for(String line : plugin.getConfig().getStringList("Messages." + messageName)) {
            messages.add(StringUtils.colorize(line));
        }
        return messages;
    }

    private Config(){}

}
