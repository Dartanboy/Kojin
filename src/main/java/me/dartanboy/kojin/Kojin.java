package me.dartanboy.kojin;

import me.dartanboy.kojin.commands.KojinCommand;
import me.dartanboy.kojin.db.KojinDB;
import me.dartanboy.kojin.db.impl.SQLKojinDB;
import me.dartanboy.kojin.db.impl.SQLiteKojinDB;
import me.dartanboy.kojin.listeners.PunishmentListener;
import me.dartanboy.kojin.punishments.PunishmentService;
import org.bukkit.plugin.java.JavaPlugin;

public class Kojin extends JavaPlugin {
    private PunishmentService punishmentService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        KojinDB db = new SQLiteKojinDB(this);
        punishmentService = new PunishmentService(this, db);

        getCommand("kojin").setExecutor(new KojinCommand(this));

        getServer().getPluginManager().registerEvents(new PunishmentListener(this), this);
    }

    public PunishmentService getPunishmentService() {
        return punishmentService;
    }

    private KojinDB createDatabase() {
        String choice = getConfig().getString("Storage.Use");
        if (choice.equalsIgnoreCase("sqlite")) {
            return new SQLKojinDB(this);
        } else if (choice.equalsIgnoreCase("mysql") || choice.equalsIgnoreCase("sql")) {
            return new SQLKojinDB(this);
        } else {
            getLogger().warning(String.format("Unknown Storage Choice '%s' - Defaulting to SQLite", choice));
            return new SQLKojinDB(this);
        }
    }
}
