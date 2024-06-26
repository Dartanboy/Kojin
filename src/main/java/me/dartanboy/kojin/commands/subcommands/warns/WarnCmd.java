package me.dartanboy.kojin.commands.subcommands.warns;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.subcommands.SubCommand;
import me.dartanboy.kojin.constants.Permissions;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class WarnCmd extends SubCommand {

    public WarnCmd(Kojin plugin) {
        super(plugin, "warn");
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if(!sender.hasPermission(Permissions.WARN)) {
            sender.sendMessage(Config.getMessage("No-Permission"));
            return true;
        }

        if(args.length < 1) {
            sender.sendMessage(Config.getMessage("Incorrect-Args")
                    .replace("<suggestion>", "/kojin warn <player> [reason]"));
            return true;
        }

        String playerName = args[0];
        StringBuilder warnMessage =
                new StringBuilder(Config.getMessage("Default-Warn-Message"));
        if(args.length > 1) {
            warnMessage = new StringBuilder();
            for(int i = 1; i < args.length; i++) {
                warnMessage.append(args[i]).append(" ");
            }
        }

        UUID targetUUID = plugin.getDatabase().getUniqueIdFromName(playerName);
        if (targetUUID == null) {
            sender.sendMessage(Config.getMessage("Player-Does-Not-Exist"));
            return true;
        }

        UUID staffUUID = sender instanceof Player player ? player.getUniqueId() : null;
        plugin.getDatabase().addWarning(targetUUID, staffUUID, warnMessage.toString());

        if(Config.getToggle("Kick-On-Warn")) {
            Player player = Bukkit.getPlayer(targetUUID);
            if (player != null) {
                player.kickPlayer(warnMessage.toString());
            }
        } else {
            Player player = Bukkit.getPlayer(targetUUID);
            if (player != null) {
                player.sendMessage(warnMessage.toString());
            }
        }

        sender.sendMessage(Config.getMessage("On-Warn")
                .replace("<player>", playerName));
        return true;
    }
}
