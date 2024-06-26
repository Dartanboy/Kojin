package me.dartanboy.kojin.commands;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.commands.subcommands.*;
import me.dartanboy.kojin.utils.Config;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

public class KojinCommand implements CommandExecutor {

    private final Kojin plugin;
    private static final List<SubCommand> subCommands = new ArrayList<>();

    public KojinCommand(Kojin plugin) {
        this.plugin = plugin;
    }

    public static void registerSubCommand(SubCommand subCommand) {
        subCommands.add(subCommand);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if(args.length == 0) {
            sender.sendMessage(Config.getMessage("Incorrect-Args")
                    .replace("<suggestion>", "/kojin help"));
            return true;
        }
        for(SubCommand subCommand : subCommands) {
            if(subCommand.getKey().equalsIgnoreCase(args[0])) {
                String[] subArgs = new String[args.length - 1];
                System.arraycopy(args, 1, subArgs, 0, args.length - 1);
                return subCommand.execute(sender, subArgs);
            }
        }

        sender.sendMessage(Config.getMessage("Incorrect-Args")
                .replace("<suggestion>", "/kojin help"));
        return true;
    }
}
