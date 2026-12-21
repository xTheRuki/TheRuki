package io.github.xtheruki.simpleessentials.commands;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AfkCommand implements CommandExecutor {

    private final SimpleEssentials plugin;

    public AfkCommand(SimpleEssentials plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.send(sender, "messages.only-players");
            return true;
        }

        boolean nowAfk = plugin.toggleAfk(player.getUniqueId());
        String path = nowAfk ? "messages.afk-on" : "messages.afk-off";
        Bukkit.broadcast(plugin.format(plugin.raw(path), "player", player.getName()));
        return true;
    }
}
