package io.github.xtheruki.deadloot.listeners;

import io.github.xtheruki.deadloot.DeadLoot;
import io.github.xtheruki.deadloot.managers.ChestManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class DeathListener implements Listener {

    private final DeadLoot plugin;

    public DeathListener(DeadLoot plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        if (!plugin.getConfig().getBoolean("settings.enabled", true)) {
            return;
        }

        Player player = event.getEntity();
        if (!player.hasPermission("deadloot.use")) {
            return;
        }

        List<ItemStack> loot = ChestManager.copyItems(event.getDrops());
        if (loot.isEmpty()) {
            return;
        }

        Location chestLocation = findChestLocation(player.getLocation());
        if (chestLocation == null) {
            return; // No safe spot found - items drop normally.
        }

        chestLocation.getBlock().setType(Material.CHEST);
        plugin.getChestManager().create(chestLocation, player.getUniqueId(), player.getName(), loot);
        event.getDrops().clear();

        if (!plugin.getConfig().getBoolean("settings.drop-experience", false)) {
            event.setDroppedExp(0);
        }

        String world = chestLocation.getWorld().getName();
        String x = String.valueOf(chestLocation.getBlockX());
        String y = String.valueOf(chestLocation.getBlockY());
        String z = String.valueOf(chestLocation.getBlockZ());

        player.sendMessage(plugin.format(plugin.raw("messages.chest-created"),
                "world", world, "x", x, "y", y, "z", z));

        if (plugin.getConfig().getBoolean("settings.broadcast-created", true)) {
            Bukkit.broadcast(plugin.format(plugin.raw("messages.created-broadcast"),
                    "player", player.getName(), "world", world, "x", x, "y", y, "z", z));
        }
    }

    private Location findChestLocation(Location from) {
        if (from.getWorld() == null) {
            return null;
        }
        int bx = from.getBlockX();
        int by = from.getBlockY();
        int bz = from.getBlockZ();

        for (int dy = 0; dy <= 5; dy++) {
            Block candidate = from.getWorld().getBlockAt(bx, by + dy, bz);
            if (isPlaceable(candidate)) {
                return candidate.getLocation();
            }
        }

        for (int radius = 1; radius <= 2; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    for (int dy = 0; dy <= 3; dy++) {
                        Block candidate = from.getWorld().getBlockAt(bx + dx, by + dy, bz + dz);
                        if (isPlaceable(candidate)) {
                            return candidate.getLocation();
                        }
                    }
                }
            }
        }
        return null;
    }

    private boolean isPlaceable(Block block) {
        return block.getType().isAir() || block.isEmpty();
    }
}
