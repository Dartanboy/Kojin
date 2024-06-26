package me.dartanboy.kojin.commands.subcommands;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.KojinCommand;
import org.bukkit.command.CommandSender;

public abstract class SubCommand {

    protected final Kojin plugin;
    protected final String key;

    public SubCommand(Kojin plugin, String key) {
        this.plugin = plugin;
        this.key = key;
        KojinCommand.registerSubCommand(this);
    }

    public String getKey() {
        return key;
    }

    public abstract boolean execute(CommandSender sender, String[] args);
}
