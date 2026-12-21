package io.github.xtheruki.deadloot.listeners;

import io.github.xtheruki.deadloot.DeadLoot;
import io.github.xtheruki.deadloot.managers.ChestManager;
import io.github.xtheruki.deadloot.models.DeathChest;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ChestListener implements Listener {

    private final DeadLoot plugin;

    public ChestListener(DeadLoot plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.CHEST) {
            return;
        }

        DeathChest chest = plugin.getChestManager().getByLocation(block.getLocation());
        if (chest == null) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (!player.hasPermission("deadloot.use")) {
            return;
        }

        if (!plugin.lockChest(chest.getId())) {
            plugin.send(player, "messages.already-open");
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, 54,
                plugin.format(plugin.raw("messages.gui-title"), "player", chest.getOwnerName()));
        List<ItemStack> items = chest.getItems();
        for (int i = 0; i < Math.min(items.size(), inventory.getSize()); i++) {
            inventory.setItem(i, items.get(i).clone());
        }

        plugin.trackOpen(player.getUniqueId(), chest.getId());
        player.openInventory(inventory);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        Integer chestId = plugin.untrackOpen(event.getPlayer().getUniqueId());
        if (chestId == null) {
            return;
        }
        plugin.unlockChest(chestId);
        saveChestContents(chestId, event.getInventory().getContents());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Integer chestId = plugin.getOpenChestId(player.getUniqueId());
        if (chestId == null) {
            return;
        }
        ItemStack[] contents = player.getOpenInventory().getTopInventory().getContents();
        plugin.untrackOpen(player.getUniqueId());
        plugin.unlockChest(chestId);
        saveChestContents(chestId, contents);
    }

    private void saveChestContents(int chestId, ItemStack[] contents) {
        DeathChest chest = plugin.getChestManager().getById(chestId);
        if (chest == null) {
            return;
        }

        List<ItemStack> remaining = new ArrayList<>();
        for (ItemStack item : contents) {
            if (item != null && !item.getType().isAir()) {
                remaining.add(item.clone());
            }
        }

        if (remaining.isEmpty()) {
            plugin.getChestManager().remove(chest);
            Block block = chest.getLocation().getBlock();
            if (block.getType() == Material.CHEST) {
                block.setType(Material.AIR);
            }
        } else {
            plugin.getChestManager().updateItems(chest, remaining);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        DeathChest chest = plugin.getChestManager().getByLocation(event.getBlock().getLocation());
        if (chest == null) {
            return;
        }

        if (!plugin.getConfig().getBoolean("settings.allow-breaking", false)) {
            event.setCancelled(true);
            plugin.send(event.getPlayer(), "messages.cannot-break");
            return;
        }

        Block block = event.getBlock();
        for (ItemStack item : chest.getItems()) {
            block.getWorld().dropItemNaturally(block.getLocation().clone().add(0.5, 0.5, 0.5), item.clone());
        }
        plugin.getChestManager().remove(chest);
        plugin.send(event.getPlayer(), "messages.chest-broken");
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block ->
                plugin.getChestManager().getByLocation(block.getLocation()) != null);
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block ->
                plugin.getChestManager().getByLocation(block.getLocation()) != null);
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getType() == Material.CHEST
                    && plugin.getChestManager().getByLocation(block.getLocation()) != null) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {
        for (Block block : event.getBlocks()) {
            if (block.getType() == Material.CHEST
                    && plugin.getChestManager().getByLocation(block.getLocation()) != null) {
                event.setCancelled(true);
                return;
            }
        }
    }
}
