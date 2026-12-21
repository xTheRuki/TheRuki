package io.github.xtheruki.simpleessentials.commands;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class AdminCommand implements CommandExecutor {

    private final SimpleEssentials plugin;

    public AdminCommand(SimpleEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleessentials.admin")) {
            plugin.send(sender, "messages.no-permission");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.getHomeManager().load();
            plugin.send(sender, "messages.reload-success");
        } else {
            plugin.send(sender, "messages.admin-usage");
        }
        return true;
    }
}
