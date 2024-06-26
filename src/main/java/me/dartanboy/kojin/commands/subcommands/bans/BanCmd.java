package me.dartanboy.kojin.commands.subcommands.bans;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.subcommands.SubCommand;
import me.dartanboy.kojin.constants.Permissions;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.Date;
import java.util.UUID;

public class BanCmd extends SubCommand {

    public BanCmd(Kojin plugin) {
        super(plugin, "ban");
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if(!sender.hasPermission(Permissions.BAN)) {
            sender.sendMessage(Config.getMessage("No-Permission"));
            return true;
        }

        if(args.length < 1) {
            sender.sendMessage(Config.getMessage("Incorrect-Args")
                    .replace("<suggestion>", "/kojin ban <player> [reason]"));
            return true;
        }

        String playerName = args[0];
        StringBuilder banMessage =
                new StringBuilder(Config.getMessage("Default-Ban-Message"));
        if(args.length > 1) {
            banMessage = new StringBuilder();
            for(int i = 1; i < args.length; i++) {
                banMessage.append(args[i]).append(" ");
            }
        }

        UUID targetUUID = plugin.getDatabase().getUniqueIdFromName(playerName);
        if (targetUUID == null) {
            sender.sendMessage(Config.getMessage("Player-Does-Not-Exist"));
            return true;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUUID);
        target.ban(banMessage.toString(), (Date) null, null);
        sender.sendMessage(Config.getMessage("On-Ban")
                .replace("<player>", playerName));
        return true;
    }
}
