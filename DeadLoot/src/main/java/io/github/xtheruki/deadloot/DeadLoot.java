package io.github.xtheruki.deadloot;

import io.github.xtheruki.deadloot.commands.DeadLootCommand;
import io.github.xtheruki.deadloot.listeners.ChestListener;
import io.github.xtheruki.deadloot.listeners.DeathListener;
import io.github.xtheruki.deadloot.managers.ChestManager;
import io.github.xtheruki.deadloot.models.DeathChest;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class DeadLoot extends JavaPlugin {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private ChestManager chestManager;
    private final Set<Integer> openChestIds = new HashSet<>();
    private final Map<UUID, Integer> openByPlayer = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.chestManager = new ChestManager(this);
        this.chestManager.load();

        if (getCommand("deadloot") != null) {
            getCommand("deadloot").setExecutor(new DeadLootCommand(this));
        }

        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new ChestListener(this), this);

        long oneMinute = 20L * 60L;
        getServer().getScheduler().runTaskTimer(this, this::cleanExpired, oneMinute, oneMinute);

        getLogger().info("DeadLoot has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("DeadLoot has been disabled.");
    }

    private void cleanExpired() {
        long expiryMinutes = getConfig().getLong("settings.expiry-minutes", 0L);
        if (expiryMinutes <= 0) {
            return;
        }
        long limitMillis = expiryMinutes * 60L * 1000L;
        long now = System.currentTimeMillis();

        for (DeathChest chest : chestManager.getAll()) {
            if (!chest.isExpired(now, limitMillis)) {
                continue;
            }
            var location = chest.getLocation();
            if (location.getWorld() != null) {
                for (ItemStack item : chest.getItems()) {
                    Item dropped = location.getWorld().dropItemNaturally(
                            location.clone().add(0.5, 0.5, 0.5), item.clone());
                    dropped.setPickupDelay(0);
                }
                if (location.getBlock().getType() == Material.CHEST) {
                    location.getBlock().setType(Material.AIR);
                }
            }
            chestManager.remove(chest);
            getLogger().info("Expired death chest #" + chest.getId() + " of "
                    + chest.getOwnerName() + " was removed and its contents dropped.");
        }
    }

    public Component format(String text, String... replacements) {
        if (text == null) {
            return Component.empty();
        }
        String result = text;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            result = result.replace("%" + replacements[i] + "%", replacements[i + 1]);
        }
        return LEGACY.deserialize(result);
    }

    public String raw(String path) {
        return getConfig().getString(path, "");
    }

    public void send(CommandSender sender, String path, String... replacements) {
        sender.sendMessage(format(raw(path), replacements));
    }

    public ChestManager getChestManager() {
        return chestManager;
    }

    public boolean lockChest(int chestId) {
        return openChestIds.add(chestId);
    }

    public void unlockChest(int chestId) {
        openChestIds.remove(chestId);
    }

    public void trackOpen(UUID playerId, int chestId) {
        openByPlayer.put(playerId, chestId);
    }

    public Integer untrackOpen(UUID playerId) {
        return openByPlayer.remove(playerId);
    }

    public Integer getOpenChestId(UUID playerId) {
        return openByPlayer.get(playerId);
    }
}
