package me.dartanboy.kojin;

import me.dartanboy.kojin.commands.KojinCommand;
import me.dartanboy.kojin.commands.subcommands.*;
import me.dartanboy.kojin.commands.subcommands.bans.BanCmd;
import me.dartanboy.kojin.commands.subcommands.bans.UnbanCmd;
import me.dartanboy.kojin.commands.subcommands.warns.InfoCmd;
import me.dartanboy.kojin.commands.subcommands.warns.WarnCmd;
import me.dartanboy.kojin.db.KojinDB;
import me.dartanboy.kojin.db.SqliteDB;
import me.dartanboy.kojin.listeners.JoinListener;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class Kojin extends JavaPlugin {

    private KojinDB kojinDB;

    @Override
    public void onEnable() {
        getConfig().options().copyDefaults(true);
        saveConfig();

        Config.init();
        // In the future, check Config for SQLITE, SQL, etc.
        kojinDB = new SqliteDB(this);

        Objects.requireNonNull(getCommand("kojin")).setExecutor(new KojinCommand(this));
        registerSubCommands();

        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
    }

    private void registerSubCommands() {
        new BanCmd(this);
        new HelpCmd(this);
        new UnbanCmd(this);
        new WarnCmd(this);
        new InfoCmd(this);
    }

    public KojinDB getDatabase() {
        return kojinDB;
    }

}
