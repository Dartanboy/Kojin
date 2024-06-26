package me.dartanboy.kojin.commands.subcommands;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.constants.Permissions;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.Date;
import java.util.UUID;

public class InfoCmd extends SubCommand {

    public InfoCmd(Kojin plugin) {
        super(plugin, "info");
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if(!sender.hasPermission(Permissions.INFO)) {
            sender.sendMessage(Config.getMessage("No-Permission"));
            return true;
        }

        if(args.length != 1) {
            sender.sendMessage(Config.getMessage("Incorrect-Args")
                    .replace("<suggestion>", "/kojin info <player>"));
            return true;
        }

        String playerName = args[0];
        UUID targetUUID = plugin.getDatabase().getUniqueIdFromName(playerName);
        if (targetUUID == null) {
            sender.sendMessage(Config.getMessage("Player-Does-Not-Exist"));
            return true;
        }

        return true;
    }
}
