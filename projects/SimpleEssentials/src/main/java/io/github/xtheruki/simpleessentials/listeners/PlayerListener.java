package io.github.xtheruki.simpleessentials.listeners;

import io.github.xtheruki.simpleessentials.SimpleEssentials;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final SimpleEssentials plugin;

    public PlayerListener(SimpleEssentials plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (!player.hasPlayedBefore()) {
            event.joinMessage(plugin.format(
                    plugin.raw("messages.first-join"), "player", player.getName()));
            return;
        }

        if (plugin.getConfig().getBoolean("settings.join-message-enabled", true)) {
            event.joinMessage(plugin.format(
                    plugin.raw("messages.join"), "player", player.getName()));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.removeAfk(player.getUniqueId());

        if (plugin.getConfig().getBoolean("settings.quit-message-enabled", true)) {
            event.quitMessage(plugin.format(
                    plugin.raw("messages.quit"), "player", player.getName()));
        }
    }
}
