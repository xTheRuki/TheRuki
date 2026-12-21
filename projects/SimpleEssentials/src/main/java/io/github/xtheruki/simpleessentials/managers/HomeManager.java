package io.github.xtheruki.simpleessentials.managers;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class HomeManager {

    private final SimpleEssentials plugin;
    private final File file;
    private YamlConfiguration config;

    public HomeManager(SimpleEssentials plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
    }

    public void load() {
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Could not create homes.yml: " + e.getMessage());
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save homes.yml: " + e.getMessage());
        }
    }

    private String path(UUID uuid, String name) {
        return "players." + uuid + "." + name.toLowerCase();
    }

    public void setHome(Player player, String name) {
        Location loc = player.getLocation();
        String base = path(player.getUniqueId(), name);
        config.set(base + ".world", loc.getWorld().getName());
        config.set(base + ".x", loc.getX());
        config.set(base + ".y", loc.getY());
        config.set(base + ".z", loc.getZ());
        config.set(base + ".yaw", loc.getYaw());
        config.set(base + ".pitch", loc.getPitch());
        save();
    }

    public boolean hasHome(Player player, String name) {
        return config.contains(path(player.getUniqueId(), name));
    }

    public Location getHome(Player player, String name) {
        String base = path(player.getUniqueId(), name);
        if (!config.contains(base)) {
            return null;
        }
        World world = Bukkit.getWorld(config.getString(base + ".world", ""));
        if (world == null) {
            return null;
        }
        return new Location(
                world,
                config.getDouble(base + ".x"),
                config.getDouble(base + ".y"),
                config.getDouble(base + ".z"),
                (float) config.getDouble(base + ".yaw"),
                (float) config.getDouble(base + ".pitch")
        );
    }

    public boolean deleteHome(Player player, String name) {
        String base = path(player.getUniqueId(), name);
        if (!config.contains(base)) {
            return false;
        }
        config.set(base, null);
        save();
        return true;
    }

    public Set<String> getHomes(Player player) {
        ConfigurationSection section = config.getConfigurationSection("players." + player.getUniqueId());
        if (section == null) {
            return Collections.emptySet();
        }
        return new HashSet<>(section.getKeys(false));
    }
}
