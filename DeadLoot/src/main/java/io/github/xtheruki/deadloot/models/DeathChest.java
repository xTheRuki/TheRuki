package io.github.xtheruki.deadloot.models;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.UUID;

public class DeathChest {

    private final int id;
    private final Location location;
    private final UUID owner;
    private final String ownerName;
    private final long createdAt;
    private List<ItemStack> items;

    public DeathChest(int id, Location location, UUID owner, String ownerName, long createdAt, List<ItemStack> items) {
        this.id = id;
        this.location = location;
        this.owner = owner;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
        this.items = items;
    }

    public int getId() {
        return id;
    }

    public Location getLocation() {
        return location;
    }

    public UUID getOwner() {
        return owner;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }

    public boolean isExpired(long now, long expiryMillis) {
        return expiryMillis > 0 && now - createdAt > expiryMillis;
    }
}
