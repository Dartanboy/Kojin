package me.dartanboy.kojin.commands.subcommands;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.command.CommandSender;

public class HelpCmd extends SubCommand {

    public HelpCmd(Kojin plugin) {
        super(plugin, "help");
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        for(String line : Config.getMultiLineMessage("Help")) {
            sender.sendMessage(line);
        }
        return true;
    }
}
