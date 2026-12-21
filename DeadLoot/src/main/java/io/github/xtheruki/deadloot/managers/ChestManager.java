package io.github.xtheruki.deadloot.managers;

import io.github.xtheruki.deadloot.DeadLoot;
import io.github.xtheruki.deadloot.models.DeathChest;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ChestManager {

    private final DeadLoot plugin;
    private final File file;
    private final Map<Integer, DeathChest> chests = new HashMap<>();
    private final Map<String, Integer> byLocation = new HashMap<>();
    private int nextId = 1;

    public ChestManager(DeadLoot plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "chests.yml");
    }

    public void load() {
        chests.clear();
        byLocation.clear();
        nextId = 1;

        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Could not create chests.yml: " + e.getMessage());
            }
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = config.getConfigurationSection("chests");
        if (root == null) {
            return;
        }

        for (String idText : root.getKeys(false)) {
            int id;
            try {
                id = Integer.parseInt(idText);
            } catch (NumberFormatException e) {
                continue;
            }
            String base = "chests." + idText;
            World world = Bukkit.getWorld(config.getString(base + ".world", ""));
            UUID owner;
            try {
                owner = UUID.fromString(config.getString(base + ".owner", ""));
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (world == null) {
                continue;
            }

            Location location = new Location(
                    world,
                    config.getInt(base + ".x"),
                    config.getInt(base + ".y"),
                    config.getInt(base + ".z")
            );
            String ownerName = config.getString(base + ".owner-name", "Unknown");
            long createdAt = config.getLong(base + ".created", System.currentTimeMillis());
            List<ItemStack> items = copyItems(config.getItemList(base + ".items"));

            DeathChest chest = new DeathChest(id, location, owner, ownerName, createdAt, items);
            chests.put(id, chest);
            byLocation.put(key(location), id);
            nextId = Math.max(nextId, id + 1);
        }
    }

    private void saveAll() {
        YamlConfiguration config = new YamlConfiguration();
        for (DeathChest chest : chests.values()) {
            String base = "chests." + chest.getId();
            Location loc = chest.getLocation();
            config.set(base + ".world", loc.getWorld().getName());
            config.set(base + ".x", loc.getBlockX());
            config.set(base + ".y", loc.getBlockY());
            config.set(base + ".z", loc.getBlockZ());
            config.set(base + ".owner", chest.getOwner().toString());
            config.set(base + ".owner-name", chest.getOwnerName());
            config.set(base + ".created", chest.getCreatedAt());
            config.set(base + ".items", chest.getItems());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save chests.yml: " + e.getMessage());
        }
    }

    private String key(Location location) {
        return location.getWorld().getName() + ";"
                + location.getBlockX() + ";" + location.getBlockY() + ";" + location.getBlockZ();
    }

    public static List<ItemStack> copyItems(List<ItemStack> source) {
        List<ItemStack> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        for (ItemStack item : source) {
            if (item != null && !item.getType().isAir()) {
                result.add(item.clone());
            }
        }
        return result;
    }

    public DeathChest create(Location location, UUID owner, String ownerName, List<ItemStack> items) {
        int id = nextId++;
        DeathChest chest = new DeathChest(id, location.clone(), owner, ownerName,
                System.currentTimeMillis(), copyItems(items));
        chests.put(id, chest);
        byLocation.put(key(location), id);
        saveAll();
        return chest;
    }

    public DeathChest getByLocation(Location location) {
        if (location.getWorld() == null) {
            return null;
        }
        Integer id = byLocation.get(key(location));
        return id == null ? null : chests.get(id);
    }

    public DeathChest getById(int id) {
        return chests.get(id);
    }

    public List<DeathChest> getAll() {
        return new ArrayList<>(chests.values());
    }

    public void updateItems(DeathChest chest, List<ItemStack> items) {
        chest.setItems(copyItems(items));
        saveAll();
    }

    public void remove(DeathChest chest) {
        chests.remove(chest.getId());
        byLocation.remove(key(chest.getLocation()));
        saveAll();
    }
}
