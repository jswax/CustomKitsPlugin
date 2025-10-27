package com.customkits.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class Kit {
    private String name;
    private Map<Integer, ItemStack> items;
    private long cooldown;
    
    public Kit(String name) {
        this.name = name;
        this.items = new HashMap<>();
        this.cooldown = 86400000L;
    }
    
    public Kit(String name, Map<Integer, ItemStack> items, long cooldown) {
        this.name = name;
        this.items = items;
        this.cooldown = cooldown == 0 ? 86400000L : cooldown;
    }
    
    public String getName() {
        return name;
    }
    
    public Map<Integer, ItemStack> getItems() {
        return items;
    }
    
    public void addItem(int slot, ItemStack item) {
        items.put(slot, item);
    }
    
    public long getCooldown() {
        return cooldown;
    }
    
    public void setCooldown(long cooldown) {
        this.cooldown = cooldown;
    }
    
    public Material getDisplayItem() {
        if (items.isEmpty()) return Material.CHEST;
        ItemStack first = items.values().iterator().next();
        return first != null ? first.getType() : Material.CHEST;
    }
}
