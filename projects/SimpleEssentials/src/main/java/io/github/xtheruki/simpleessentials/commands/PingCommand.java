package io.github.xtheruki.simpleessentials.commands;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PingCommand implements CommandExecutor {

    private final SimpleEssentials plugin;

    public PingCommand(SimpleEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player target;

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                plugin.send(sender, "messages.ping-console-usage");
                return true;
            }
            target = player;
        } else {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                plugin.send(sender, "messages.player-not-found", "player", args[0]);
                return true;
            }
        }

        int ping = target.getPing();
        if (target.equals(sender)) {
            plugin.send(sender, "messages.ping", "ping", String.valueOf(ping));
        } else {
            plugin.send(sender, "messages.ping-other",
                    "player", target.getName(),
                    "ping", String.valueOf(ping));
        }
        return true;
    }
}
