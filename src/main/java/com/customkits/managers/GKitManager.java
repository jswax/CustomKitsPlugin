package com.customkits.managers;

import com.customkits.CustomKits;
import com.customkits.models.GKit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GKitManager {
    
    private File gkitsFile;
    private FileConfiguration gkitsConfig;
    private Map<String, GKit> gkits;
    private Map<UUID, Map<String, Long>> cooldowns;
    
    public GKitManager(CustomKits plugin) {
        this.gkits = new HashMap<>();
        this.cooldowns = new HashMap<>();
        
        gkitsFile = new File(plugin.getDataFolder(), "gkits.yml");
        if (!gkitsFile.exists()) {
            try {
                gkitsFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        loadGKits();
        loadCooldowns();
    }
    
    public void saveGKits() {
        try {
            if (gkitsConfig == null) {
                gkitsConfig = YamlConfiguration.loadConfiguration(gkitsFile);
            }
            
            for (Map.Entry<String, GKit> entry : gkits.entrySet()) {
                GKit gkit = entry.getValue();
                for (Map.Entry<Integer, ItemStack> itemEntry : gkit.getItems().entrySet()) {
                    gkitsConfig.set("gkits." + entry.getKey() + ".items." + itemEntry.getKey(), itemEntry.getValue());
                }
                gkitsConfig.set("gkits." + entry.getKey() + ".cooldown", gkit.getCooldown());
            }
            
            gkitsConfig.save(gkitsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadGKits() {
        gkitsConfig = YamlConfiguration.loadConfiguration(gkitsFile);
        
        if (!gkitsConfig.contains("gkits")) {
            return;
        }
        
        for (String key : gkitsConfig.getConfigurationSection("gkits").getKeys(false)) {
            Map<Integer, ItemStack> items = new HashMap<>();
            
            if (gkitsConfig.contains("gkits." + key + ".items")) {
                for (String slotStr : gkitsConfig.getConfigurationSection("gkits." + key + ".items").getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotStr);
                        ItemStack item = gkitsConfig.getItemStack("gkits." + key + ".items." + slot);
                        if (item != null) {
                            items.put(slot, item);
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
            
            long cooldown = gkitsConfig.getLong("gkits." + key + ".cooldown", 0);
            GKit gkit = new GKit(key, items, cooldown);
            gkits.put(key, gkit);
        }
    }
    
    public void loadCooldowns() {
        if (!gkitsConfig.contains("cooldowns")) {
            return;
        }
        
        for (String uuidStr : gkitsConfig.getConfigurationSection("cooldowns").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                Map<String, Long> playerCooldowns = new HashMap<>();
                
                for (String kitName : gkitsConfig.getConfigurationSection("cooldowns." + uuidStr).getKeys(false)) {
                    long time = gkitsConfig.getLong("cooldowns." + uuidStr + "." + kitName);
                    playerCooldowns.put(kitName, time);
                }
                
                cooldowns.put(uuid, playerCooldowns);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
    }
    
    public void createGKit(String name) {
        GKit gkit = new GKit(name);
        gkits.put(name, gkit);
        saveGKits();
    }
    
    public void deleteGKit(String name) {
        gkits.remove(name);
        gkitsConfig.set("gkits." + name, null);
        saveGKits();
    }
    
    public GKit getGKit(String name) {
        return gkits.get(name);
    }
    
    public Map<String, GKit> getGKits() {
        return gkits;
    }
    
    public boolean hasCooldown(UUID player, String kitName) {
        if (!cooldowns.containsKey(player)) return false;
        if (!cooldowns.get(player).containsKey(kitName)) return false;
        
        long lastUsed = cooldowns.get(player).get(kitName);
        GKit gkit = gkits.get(kitName);
        if (gkit == null) return false;
        
        return System.currentTimeMillis() - lastUsed < gkit.getCooldown();
    }
    
    public long getRemainingCooldown(UUID player, String kitName) {
        if (!cooldowns.containsKey(player)) return 0;
        if (!cooldowns.get(player).containsKey(kitName)) return 0;
        
        long lastUsed = cooldowns.get(player).get(kitName);
        GKit gkit = gkits.get(kitName);
        if (gkit == null) return 0;
        
        long remaining = gkit.getCooldown() - (System.currentTimeMillis() - lastUsed);
        return remaining > 0 ? remaining : 0;
    }
    
    public void setCooldown(UUID player, String kitName) {
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(player, k -> new HashMap<>());
        playerCooldowns.put(kitName, System.currentTimeMillis());
        saveGKits();
    }
    
    public void resetCooldowns(UUID player) {
        cooldowns.remove(player);
        gkitsConfig.set("cooldowns." + player.toString(), null);
        try {
            gkitsConfig.save(gkitsFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
