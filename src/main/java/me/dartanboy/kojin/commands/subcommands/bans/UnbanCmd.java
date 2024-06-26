package me.dartanboy.kojin.commands.subcommands.bans;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.subcommands.SubCommand;
import me.dartanboy.kojin.constants.Permissions;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.ban.ProfileBanList;
import org.bukkit.command.CommandSender;

import java.util.UUID;

public class UnbanCmd extends SubCommand {

    public UnbanCmd(Kojin plugin) {
        super(plugin, "unban");
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if(!sender.hasPermission(Permissions.UNBAN)) {
            sender.sendMessage(Config.getMessage("No-Permission"));
            return true;
        }

        if(args.length != 1) {
            sender.sendMessage(Config.getMessage("Incorrect-Args")
                    .replace("<suggestion>", "/kojin unban <player>"));
            return true;
        }

        String playerName = args[0];
        UUID targetUUID = plugin.getDatabase().getUniqueIdFromName(playerName);
        if (targetUUID == null) {
            sender.sendMessage(Config.getMessage("Player-Does-Not-Exist"));
            return true;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUUID);
        ((ProfileBanList)Bukkit.getServer().getBanList(BanList.Type.PROFILE))
                .pardon(target.getPlayerProfile());
        sender.sendMessage(Config.getMessage("On-Unban")
                .replace("<player>", playerName));
        return true;
    }
}
