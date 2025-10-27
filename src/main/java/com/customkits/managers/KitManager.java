package com.customkits.managers;

import com.customkits.CustomKits;
import com.customkits.models.Kit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KitManager {
    
    private CustomKits plugin;
    private File kitsFile;
    private FileConfiguration kitsConfig;
    private Map<String, Kit> kits;
    private Map<UUID, Map<String, Long>> cooldowns;
    
    public KitManager(CustomKits plugin) {
        this.plugin = plugin;
        this.kits = new HashMap<>();
        this.cooldowns = new HashMap<>();
        
        kitsFile = new File(plugin.getDataFolder(), "kits.yml");
        if (!kitsFile.exists()) {
            try {
                kitsFile.createNewFile();
                
                File essentialsDir = new File(plugin.getDataFolder().getParentFile(), "Essentials");
                File essentialsKitsFile = new File(essentialsDir, "kits.yml");
                
                if (essentialsKitsFile.exists()) {
                    plugin.getLogger().info("Importing kits from Essentials...");
                    importFromEssentials(essentialsKitsFile);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        loadKits();
        registerAllPermissions();
    }
    
    private void registerAllPermissions() {
        for (String kitName : kits.keySet()) {
            String permission = "customkits.kit." + kitName.toLowerCase();
            if (plugin.getServer().getPluginManager().getPermission(permission) == null) {
                registerPermission(permission);
            }
        }
    }
    
    private void importFromEssentials(File essentialsKitsFile) {
        try {
            FileConfiguration essentialsConfig = YamlConfiguration.loadConfiguration(essentialsKitsFile);
            
            if (!essentialsConfig.contains("kits")) {
                plugin.getLogger().info("No kits in Essentials config");
                return;
            }
            
            int imported = 0;
            for (String kitName : essentialsConfig.getConfigurationSection("kits").getKeys(false)) {
                Kit kit = new Kit(kitName);
                
                if (essentialsConfig.contains("kits." + kitName + ".delay")) {
                    long delay = essentialsConfig.getLong("kits." + kitName + ".delay", 0);
                    kit.setCooldown(delay * 1000);
                }
                
                if (essentialsConfig.contains("kits." + kitName + ".items")) {
                    List<?> itemsList = essentialsConfig.getList("kits." + kitName + ".items");
                    if (itemsList != null) {
                        int slot = 0;
                        for (Object itemObj : itemsList) {
                            try {
                                ItemStack item = null;
                                
                                if (itemObj instanceof ItemStack) {
                                    item = (ItemStack) itemObj;
                                } else if (itemObj instanceof Map) {
                                    @SuppressWarnings("unchecked")
                                    ItemStack deserialized = ItemStack.deserialize((Map<String, Object>) itemObj);
                                    item = deserialized;
                                } else if (itemObj instanceof String) {
                                    String itemStr = itemObj.toString();
                                    if (itemStr.contains(" ")) {
                                        String[] parts = itemStr.split(" ");
                                        Material mat = Material.matchMaterial(parts[0]);
                                        if (mat != null) {
                                            item = new ItemStack(mat);
                                            if (parts.length > 1 && parts[1].matches("\\d+")) {
                                                item.setAmount(Integer.parseInt(parts[1]));
                                            }
                                        }
                                    }
                                }
                                
                                if (item != null && item.getType() != Material.AIR) {
                                    kit.addItem(slot, item);
                                    slot++;
                                }
                            } catch (Exception e) {
                                plugin.getLogger().warning("Failed to parse item in kit " + kitName + ": " + e.getMessage());
                            }
                        }
                        plugin.getLogger().info("Imported kit " + kitName + " with " + slot + " items");
                        imported++;
                    }
                }
                
                kits.put(kitName, kit);
            }
            
            plugin.getLogger().info("Imported " + imported + " kits from Essentials");
            kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
            saveKits();
            
        } catch (Exception e) {
            plugin.getLogger().severe("Error importing from Essentials: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void saveKits() {
        try {
            if (kitsConfig == null) {
                kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
            }
            
            for (Map.Entry<String, Kit> entry : kits.entrySet()) {
                Kit kit = entry.getValue();
                for (Map.Entry<Integer, ItemStack> itemEntry : kit.getItems().entrySet()) {
                    kitsConfig.set("kits." + entry.getKey() + ".items." + itemEntry.getKey(), itemEntry.getValue());
                }
                kitsConfig.set("kits." + entry.getKey() + ".cooldown", kit.getCooldown());
            }
            
            
            kitsConfig.save(kitsFile);
            saveKitsToTxt();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void saveKitsToTxt() {
        try {
            File txtFile = new File(plugin.getDataFolder(), "kits_data.txt");
            java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(txtFile));
            
            writer.println("=== CustomKits Data Export ===");
            writer.println("Generated: " + new java.util.Date());
            writer.println();
            
            writer.println("=== Kits ===");
            for (Map.Entry<String, Kit> entry : kits.entrySet()) {
                Kit kit = entry.getValue();
                writer.println("Kit: " + entry.getKey());
                writer.println("  Cooldown: " + (kit.getCooldown() / 1000) + " seconds");
                writer.println("  Items:");
                for (Map.Entry<Integer, ItemStack> itemEntry : kit.getItems().entrySet()) {
                    ItemStack item = itemEntry.getValue();
                    writer.println("    Slot " + itemEntry.getKey() + ": " + item.getType() + " x" + item.getAmount());
                }
                writer.println();
            }
            
            writer.println("=== Player Cooldowns ===");
            File playerDataFolder = new File(plugin.getDataFolder(), "playerdata");
            if (playerDataFolder.exists()) {
                File[] playerFiles = playerDataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
                if (playerFiles != null) {
                    for (File playerFile : playerFiles) {
                        try {
                            FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
                            writer.println("Player: " + playerFile.getName().replace(".yml", ""));
                            if (playerConfig.contains("cooldowns")) {
                                for (String kitName : playerConfig.getConfigurationSection("cooldowns").getKeys(false)) {
                                    long timestamp = playerConfig.getLong("cooldowns." + kitName);
                                    Kit kit = kits.get(kitName);
                                    if (kit != null) {
                                        long remaining = kit.getCooldown() - (System.currentTimeMillis() - timestamp);
                                        if (remaining > 0) {
                                            writer.println("  Kit '" + kitName + "': " + (remaining / 1000) + " seconds remaining");
                                        }
                                    }
                                }
                            }
                            writer.println();
                        } catch (Exception e) {
                            writer.println("Error reading file: " + playerFile.getName());
                        }
                    }
                }
            }
            
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadKits() {
        kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
        
        if (kitsConfig == null) {
            kitsConfig = YamlConfiguration.loadConfiguration(kitsFile);
        }
        
        if (!kitsConfig.contains("kits")) {
            plugin.getLogger().info("No kits found in config");
            return;
        }
        
        int kitsLoaded = 0;
        for (String key : kitsConfig.getConfigurationSection("kits").getKeys(false)) {
            Map<Integer, ItemStack> items = new HashMap<>();
            
            if (kitsConfig.contains("kits." + key + ".items")) {
                for (String slotStr : kitsConfig.getConfigurationSection("kits." + key + ".items").getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotStr);
                        ItemStack item = kitsConfig.getItemStack("kits." + key + ".items." + slot);
                        if (item != null) {
                            items.put(slot, item);
                        }
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
            
            long cooldown = kitsConfig.getLong("kits." + key + ".cooldown", 86400000L);
            Kit kit = new Kit(key, items, cooldown);
            kits.put(key, kit);
            kitsLoaded++;
            plugin.getLogger().info("Loaded kit: " + key + " with " + items.size() + " items");
        }
        
        plugin.getLogger().info("Loaded " + kitsLoaded + " kits total");
    }
    
    
    public void createKit(String name) {
        Kit kit = new Kit(name);
        kits.put(name, kit);
        saveKits();
        
        String permission = "customkits.kit." + name.toLowerCase();
        if (plugin.getServer().getPluginManager().getPermission(permission) == null) {
            registerPermission(permission);
        }
    }
    
    private void registerPermission(String permission) {
        plugin.getServer().getPluginManager().addPermission(new org.bukkit.permissions.Permission(permission, "Permission to use a specific kit", org.bukkit.permissions.PermissionDefault.OP));
    }
    
    public void deleteKit(String name) {
        kits.remove(name);
        kitsConfig.set("kits." + name, null);
        saveKits();
    }
    
    public Kit getKit(String name) {
        return kits.get(name);
    }
    
    public Map<String, Kit> getKits() {
        return kits;
    }
    
    public boolean hasCooldown(UUID player, String kitName) {
        if (!cooldowns.containsKey(player)) {
            loadPlayerCooldowns(player);
            if (!cooldowns.containsKey(player)) return false;
        }
        
        if (!cooldowns.get(player).containsKey(kitName)) return false;
        
        long lastUsed = cooldowns.get(player).get(kitName);
        Kit kit = kits.get(kitName);
        if (kit == null) return false;
        
        return System.currentTimeMillis() - lastUsed < kit.getCooldown();
    }
    
    public long getRemainingCooldown(UUID player, String kitName) {
        if (!cooldowns.containsKey(player)) {
            loadPlayerCooldowns(player);
            if (!cooldowns.containsKey(player)) return 0;
        }
        
        if (!cooldowns.get(player).containsKey(kitName)) return 0;
        
        long lastUsed = cooldowns.get(player).get(kitName);
        Kit kit = kits.get(kitName);
        if (kit == null) return 0;
        
        long remaining = kit.getCooldown() - (System.currentTimeMillis() - lastUsed);
        return remaining > 0 ? remaining : 0;
    }
    
    public void setCooldown(UUID player, String kitName) {
        long currentTime = System.currentTimeMillis();
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(player, k -> new HashMap<>());
        playerCooldowns.put(kitName, currentTime);
        
        savePlayerCooldown(player);
    }
    
    private void savePlayerCooldown(UUID player) {
        try {
            File playerDataFolder = new File(plugin.getDataFolder(), "playerdata");
            if (!playerDataFolder.exists()) {
                playerDataFolder.mkdirs();
            }
            
            File playerFile = new File(playerDataFolder, player.toString() + ".yml");
            FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
            
            Map<String, Long> playerCooldowns = cooldowns.get(player);
            if (playerCooldowns != null) {
                for (Map.Entry<String, Long> entry : playerCooldowns.entrySet()) {
                    playerConfig.set("cooldowns." + entry.getKey(), entry.getValue());
                }
                playerConfig.save(playerFile);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save cooldown for player " + player);
            e.printStackTrace();
        }
    }
    
    public void loadPlayerCooldowns(UUID player) {
        try {
            File playerDataFolder = new File(plugin.getDataFolder(), "playerdata");
            File playerFile = new File(playerDataFolder, player.toString() + ".yml");
            
            if (!playerFile.exists()) {
                return;
            }
            
            FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
            if (playerConfig.contains("cooldowns")) {
                Map<String, Long> playerCooldowns = new HashMap<>();
                for (String kitName : playerConfig.getConfigurationSection("cooldowns").getKeys(false)) {
                    long time = playerConfig.getLong("cooldowns." + kitName);
                    playerCooldowns.put(kitName, time);
                }
                cooldowns.put(player, playerCooldowns);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load cooldowns for player " + player);
            e.printStackTrace();
        }
    }
    
    public void resetCooldowns(UUID player) {
        cooldowns.remove(player);
        
        try {
            File playerDataFolder = new File(plugin.getDataFolder(), "playerdata");
            File playerFile = new File(playerDataFolder, player.toString() + ".yml");
            
            if (playerFile.exists()) {
                FileConfiguration playerConfig = YamlConfiguration.loadConfiguration(playerFile);
                playerConfig.set("cooldowns", null);
                playerConfig.save(playerFile);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public Map<UUID, Map<String, Long>> getCooldowns() {
        return cooldowns;
    }
    
    public void unloadInactivePlayers() {
        java.util.Set<UUID> onlineUUIDs = new java.util.HashSet<>();
        for (org.bukkit.entity.Player player : plugin.getServer().getOnlinePlayers()) {
            onlineUUIDs.add(player.getUniqueId());
        }
        
        int unloaded = 0;
        for (UUID uuid : new java.util.HashSet<>(cooldowns.keySet())) {
            if (!onlineUUIDs.contains(uuid)) {
                cooldowns.remove(uuid);
                unloaded++;
            }
        }
        
        if (unloaded > 0) {
            plugin.getLogger().info("Unloaded " + unloaded + " inactive player cooldowns from memory");
        }
    }
}
