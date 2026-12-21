package io.github.xtheruki.deadloot.commands;

import io.github.xtheruki.deadloot.DeadLoot;
import io.github.xtheruki.deadloot.models.DeathChest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class DeadLootCommand implements CommandExecutor {

    private final DeadLoot plugin;

    public DeadLootCommand(DeadLoot plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("deadloot.admin")) {
            plugin.send(sender, "messages.no-permission");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.getChestManager().load();
            plugin.send(sender, "messages.reload-success");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            List<DeathChest> chests = plugin.getChestManager().getAll();
            if (chests.isEmpty()) {
                plugin.send(sender, "messages.list-empty");
                return true;
            }
            plugin.send(sender, "messages.list-header", "count", String.valueOf(chests.size()));
            for (DeathChest chest : chests) {
                var loc = chest.getLocation();
                plugin.send(sender, "messages.list-entry",
                        "id", String.valueOf(chest.getId()),
                        "player", chest.getOwnerName(),
                        "world", loc.getWorld().getName(),
                        "x", String.valueOf(loc.getBlockX()),
                        "y", String.valueOf(loc.getBlockY()),
                        "z", String.valueOf(loc.getBlockZ()));
            }
            return true;
        }

        plugin.send(sender, "messages.admin-usage");
        return true;
    }
}
