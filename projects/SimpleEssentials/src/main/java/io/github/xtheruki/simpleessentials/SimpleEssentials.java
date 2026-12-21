package io.github.xtheruki.simpleessentials;

import io.github.xtheruki.simpleessentials.commands.AdminCommand;
import io.github.xtheruki.simpleessentials.commands.AfkCommand;
import io.github.xtheruki.simpleessentials.commands.HomeCommand;
import io.github.xtheruki.simpleessentials.commands.PingCommand;
import io.github.xtheruki.simpleessentials.listeners.PlayerListener;
import io.github.xtheruki.simpleessentials.managers.HomeManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SimpleEssentials extends JavaPlugin {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private final Set<UUID> afkPlayers = new HashSet<>();
    private HomeManager homeManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.homeManager = new HomeManager(this);
        this.homeManager.load();

        AfkCommand afkCommand = new AfkCommand(this);
        PingCommand pingCommand = new PingCommand(this);
        HomeCommand homeCommand = new HomeCommand(this);

        if (getCommand("afk") != null) {
            getCommand("afk").setExecutor(afkCommand);
        }
        if (getCommand("ping") != null) {
            getCommand("ping").setExecutor(pingCommand);
        }
        if (getCommand("sethome") != null) {
            getCommand("sethome").setExecutor(homeCommand);
        }
        if (getCommand("home") != null) {
            getCommand("home").setExecutor(homeCommand);
        }
        if (getCommand("delhome") != null) {
            getCommand("delhome").setExecutor(homeCommand);
        }
        if (getCommand("homes") != null) {
            getCommand("homes").setExecutor(homeCommand);
        }
        if (getCommand("theruki") != null) {
            getCommand("theruki").setExecutor(new AdminCommand(this));
        }

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getLogger().info("SimpleEssentials has been enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SimpleEssentials has been disabled.");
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

    public HomeManager getHomeManager() {
        return homeManager;
    }

    public boolean isAfk(UUID uuid) {
        return afkPlayers.contains(uuid);
    }

    /** Returns the new AFK state: true if the player is now AFK. */
    public boolean toggleAfk(UUID uuid) {
        if (afkPlayers.remove(uuid)) {
            return false;
        }
        afkPlayers.add(uuid);
        return true;
    }

    public void removeAfk(UUID uuid) {
        afkPlayers.remove(uuid);
    }
}
