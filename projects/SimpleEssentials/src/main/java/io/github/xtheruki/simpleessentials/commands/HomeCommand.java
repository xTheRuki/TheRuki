package io.github.xtheruki.simpleessentials.commands;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Set;

public class HomeCommand implements CommandExecutor {

    private final SimpleEssentials plugin;

    public HomeCommand(SimpleEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.send(sender, "messages.only-players");
            return true;
        }

        String homeName = args.length > 0 ? args[0] : "default";

        switch (command.getName().toLowerCase()) {
            case "sethome":
                plugin.getHomeManager().setHome(player, homeName);
                plugin.send(sender, "messages.home-set", "home", homeName);
                break;

            case "home":
                var location = plugin.getHomeManager().getHome(player, homeName);
                if (location == null) {
                    plugin.send(sender, "messages.home-not-found", "home", homeName);
                } else {
                    player.teleport(location);
                    plugin.send(sender, "messages.home-teleported", "home", homeName);
                }
                break;

            case "delhome":
                if (plugin.getHomeManager().deleteHome(player, homeName)) {
                    plugin.send(sender, "messages.home-deleted", "home", homeName);
                } else {
                    plugin.send(sender, "messages.home-not-found", "home", homeName);
                }
                break;

            case "homes":
                Set<String> homes = plugin.getHomeManager().getHomes(player);
                if (homes.isEmpty()) {
                    plugin.send(sender, "messages.homes-empty");
                } else {
                    plugin.send(sender, "messages.homes-header");
                    for (String home : homes) {
                        plugin.send(sender, "messages.homes-entry", "home", home);
                    }
                }
                break;

            default:
                break;
        }
        return true;
    }
}
