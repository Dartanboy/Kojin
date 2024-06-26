package me.dartanboy.kojin.commands.subcommands.warns;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.subcommands.SubCommand;
import me.dartanboy.kojin.constants.Permissions;
import me.dartanboy.kojin.entities.Warning;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.command.CommandSender;

import java.util.List;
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

        List<Warning> warnings = plugin.getDatabase().getWarnings(targetUUID);
        int warningCount = warnings.size();

        String warningsHeader = Config.getMessage("Get-Warnings-Header")
                .replace("<player>", playerName)
                .replace("<amount>", String.valueOf(warningCount));
        sender.sendMessage(warningsHeader);
        int num = 0;
        for (Warning warning : warnings) {
            if(num >= 5) {
                sender.sendMessage(Config.getMessage("Warnings-Cutoff"));
                break;
            }
            String staffName =warning.getStaffUUID() == null ?
                    "Console" : plugin.getDatabase().getNameFromUniqueId(warning.getStaffUUID());
            String line = Config.getMessage("Get-Warnings-Format")
                    .replace("<num>", String.valueOf(++num))
                    .replace("<reason>", warning.getReason())
                    .replace("<staff>", staffName);
            sender.sendMessage(line);
        }

        return true;
    }
}
