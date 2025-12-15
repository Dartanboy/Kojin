package me.dartanboy.kojin.commands;

import me.dartanboy.kojin.Kojin;
import me.dartanboy.kojin.punishments.Punisher;
import me.dartanboy.kojin.punishments.Punishment;
import me.dartanboy.kojin.punishments.gui.PunishGUI;
import me.dartanboy.kojin.utils.OfflineUtils;
import me.dartanboy.kojin.utils.PermissionUtils;
import me.dartanboy.kojin.utils.StringUtils;
import me.dartanboy.kojin.utils.TimeUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Arrays;
import java.util.List;

public class KojinCommand implements CommandExecutor {
    private final Kojin plugin;
    private final Punisher punisher;

    public KojinCommand(Kojin plugin) {
        this.plugin = plugin;
        this.punisher = new Punisher(plugin);
    }

    private boolean checkPermission(CommandSender sender, String permission) {
        if (!PermissionUtils.hasPermission(sender, permission)) {
            String message = StringUtils.colorize(plugin.getConfig().getString("Messages.No-Permission"));
            sender.sendMessage(message);
            return false;
        }

        return true;
    }

    private void sendSuggestion(CommandSender sender, String suggestion) {
        String suggest = StringUtils.colorize(plugin.getConfig().getString("Messages.Incorrect-Args"));
        suggest = suggest.replace("<suggestion>", suggestion);
        sender.sendMessage(suggest);
    }

    private void handleHelp(CommandSender sender) {
        if (!checkPermission(sender, "kojin.help")) {
            return;
        }

        sender.sendMessage(ChatColor.BLUE + "=-=-= " + ChatColor.GOLD + "Kojin Help Menu" + ChatColor.BLUE + " =-=-=");
        sender.sendMessage(ChatColor.YELLOW + "/kojin ban <player> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Ban <player>, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin tempban <player> <duration> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Ban <player> for <duration>, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin unban <player>" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Unban <player>");
        sender.sendMessage(ChatColor.YELLOW + "/kojin banip <player> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Ban <player>'s IP, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin unbanip <player>" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Unban <player>'s IP");
        sender.sendMessage(ChatColor.YELLOW + "/kojin mute <player> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Mute <player>, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin tempmute <player> <duration> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Mute <player> for <duration>, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin unmute <player>" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "unmute <player>");
        sender.sendMessage(ChatColor.YELLOW + "/kojin kick <player> [reason]" +
                ChatColor.WHITE + " - " + ChatColor.GOLD + "Kick <player>, optionally give a reason");
        sender.sendMessage(ChatColor.YELLOW + "/kojin history <player> [page]" + ChatColor.WHITE + " - " +
                ChatColor.GOLD + "Show punishment history for <player>");
        sender.sendMessage(ChatColor.YELLOW + "/kojin help" + ChatColor.WHITE + " - " +
                ChatColor.GOLD + "Show this help menu");

    }

    private void handleBan(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.ban")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin ban <player> [reason]");
            return;
        }

        String targetName = args[1];
        String reason = args.length >= 3
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");


        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);
        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.ban(sender, target, targetName, reason);
    }

    private void handleBanIP(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.banip")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin banip <player> [reason]");
            return;
        }

        String reason = args.length >= 3
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Ban-IP"))
                    .replace("<player>", args[1]));
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.banip(sender, target, reason);
    }

    private void handleUnban(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.unban")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin unban <player>");
            return;
        }

        String targetName = args[1];

        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            // TODO: Cache in Kojin database instead of depending on Bukkit's deprecated method, but we can do this later
            target = Bukkit.getOfflinePlayer(targetName);
        }

        punisher.unban(sender, target, targetName);
    }

    private void handleUnbanIP(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.unbanip")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin unbanip <player>");
            return;
        }

        String targetName = args[1];

        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            // TODO: Cache in Kojin database instead of depending on Bukkit's deprecated method, but we can do this later
            target = Bukkit.getOfflinePlayer(targetName);
        }

        punisher.unbanip(sender, target, targetName);
    }

    private void handleKick(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.kick")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin kick <player> [reason]");
            return;
        }

        String targetName = args[1];
        String reason = args.length >= 3
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");


        Player target = Bukkit.getPlayer(targetName);
        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Kick-Offline"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.kick(sender, target, reason);
    }

    private void handleHistory(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.history")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin history <player> [page]");
            return;
        }

        int page = 1;
        if (args.length == 3) {
            try {
                page = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Not-A-Number")));
                return;
            }
        }

        String targetName = args[1];
        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (page < 1) {
            page = 1;
        }

        List<Punishment> history = plugin.getPunishmentService().getPunishmentHistory(target.getUniqueId());

        if (history.isEmpty()) {
            sender.sendMessage(ChatColor.GREEN + "No punishment history for " + targetName);
            return;
        }

        final int PUNISHMENTS_PER_PAGE = 2;
        int punishmentCount = history.size();
        int pageCount = (int) Math.ceil((double) punishmentCount / PUNISHMENTS_PER_PAGE);
        page = Math.min(page, pageCount);

        sender.sendMessage(ChatColor.GOLD + "Punishment history for " + targetName + ":");

        int startIndex = (page - 1) * PUNISHMENTS_PER_PAGE;
        int endIndex = Math.min(startIndex + PUNISHMENTS_PER_PAGE, history.size());

        for (int i = startIndex; i < endIndex; i++) {
            sender.sendMessage(history.get(i).toString());
        }

        if (history.size() > PUNISHMENTS_PER_PAGE) {
            sender.sendMessage(ChatColor.GRAY + "Page " + page + " of " + pageCount);
        }
    }

    private void handleTempban(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.tempban")) {
            return;
        }

        if (args.length < 3) {
            sendSuggestion(sender, "/kojin tempban <player> <duration> [reason]");
            return;
        }

        String targetName = args[1];
        String durationString = args[2];
        long durationMillis = TimeUtils.parseDuration(durationString);
        String reason = args.length >= 4
                ? String.join(" ", Arrays.copyOfRange(args, 3, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");


        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);
        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.tempban(sender, target, targetName, reason, durationMillis);
    }

    private void handleMute(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.mute")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin mute <player> [reason]");
            return;
        }

        String targetName = args[1];
        String reason = args.length >= 3
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");


        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);
        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.mute(sender, target, targetName, reason);
    }

    private void handleTempmute(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.tempmute")) {
            return;
        }

        if (args.length < 3) {
            sendSuggestion(sender, "/kojin tempmute <player> <duration> [reason]");
            return;
        }

        String targetName = args[1];
        String durationString = args[2];
        long durationMillis = TimeUtils.parseDuration(durationString);
        String reason = args.length >= 4
                ? String.join(" ", Arrays.copyOfRange(args, 3, args.length))
                : plugin.getConfig().getString("Settings.Default-Reason");


        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);
        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        if (sender instanceof Player player && player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Cannot-Self-Punish")));
            return;
        }

        punisher.tempmute(sender, target, targetName, reason, durationMillis);
    }

    private void handleUnmute(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.unmute")) {
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin unmute <player>");
            return;
        }

        String targetName = args[1];

        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            // TODO: Cache in Kojin database instead of depending on Bukkit's deprecated method, but we can do this later
            target = Bukkit.getOfflinePlayer(targetName);
        }

        punisher.unmute(sender, target, targetName);
    }

    private void handlePunish(CommandSender sender, String[] args) {
        if (!checkPermission(sender, "kojin.punish")) {
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(StringUtils.colorize(plugin.getConfig().getString("Messages.Must-Be-A-Player")));
            return;
        }

        if (args.length < 2) {
            sendSuggestion(sender, "/kojin punish <player>");
            return;
        }

        String targetName = args[1];

        OfflinePlayer target = OfflineUtils.getOfflinePlayerIfCached(targetName);

        if (target == null) {
            sender.sendMessage(
                    StringUtils.colorize(plugin.getConfig().getString("Messages.Never-Joined"))
                            .replace("<player>", targetName)
            );
            return;
        }

        Inventory inventory = PunishGUI.createPunishGUI(target.getName() == null ? targetName : target.getName());
        player.openInventory(inventory);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sendSuggestion(sender, "/kojin help");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch(subCommand) {
            case "ban":
                handleBan(sender, args);
                return true;
            case "help":
                handleHelp(sender);
                return true;
            case "history":
                handleHistory(sender, args);
                return true;
            case "tempban":
                handleTempban(sender, args);
                return true;
            case "unban":
                handleUnban(sender, args);
                return true;
            case "kick":
                handleKick(sender, args);
                return true;
            case "mute":
                handleMute(sender, args);
                return true;
            case "tempmute":
                handleTempmute(sender, args);
                return true;
            case "unmute":
                handleUnmute(sender, args);
                return true;
            case "banip":
                handleBanIP(sender, args);
                return true;
            case "unbanip":
                handleUnbanIP(sender, args);
                return true;
            case "punish":
                handlePunish(sender, args);
                return true;
            default:
                sendSuggestion(sender, "/kojin help");
                return true;
        }
    }
}
