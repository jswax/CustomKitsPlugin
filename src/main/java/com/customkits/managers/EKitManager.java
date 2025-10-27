package com.customkits.managers;

import com.customkits.CustomKits;
import com.customkits.models.EKit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EKitManager {
    
    private File ekitsFile;
    private FileConfiguration ekitsConfig;
    private Map<String, EKit> ekits;
    private Map<UUID, Map<String, String>> playerStages;
    
    public EKitManager(CustomKits plugin) {
        this.ekits = new HashMap<>();
        this.playerStages = new HashMap<>();
        
        ekitsFile = new File(plugin.getDataFolder(), "ekits.yml");
        if (!ekitsFile.exists()) {
            try {
                ekitsFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        loadEKits();
        loadPlayerStages();
    }
    
    public void saveEKits() {
        try {
            if (ekitsConfig == null) {
                ekitsConfig = YamlConfiguration.loadConfiguration(ekitsFile);
            }
            
            for (Map.Entry<String, EKit> entry : ekits.entrySet()) {
                EKit ekit = entry.getValue();
                
                for (Map.Entry<String, EKit.KitStage> stageEntry : ekit.getStages().entrySet()) {
                    EKit.KitStage stage = stageEntry.getValue();
                    String path = "ekits." + entry.getKey() + ".stages." + stageEntry.getKey() + ".";
                    
                    for (Map.Entry<Integer, ItemStack> itemEntry : stage.getItems().entrySet()) {
                        ekitsConfig.set(path + "items." + itemEntry.getKey(), itemEntry.getValue());
                    }
                    ekitsConfig.set(path + "nextStage", stage.getNextStage());
                    ekitsConfig.set(path + "unlockTime", stage.getUnlockTime());
                }
            }
            
            ekitsConfig.save(ekitsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void loadEKits() {
        ekitsConfig = YamlConfiguration.loadConfiguration(ekitsFile);
        
        if (!ekitsConfig.contains("ekits")) {
            return;
        }
        
        for (String key : ekitsConfig.getConfigurationSection("ekits").getKeys(false)) {
            Map<String, EKit.KitStage> stages = new HashMap<>();
            
            if (ekitsConfig.contains("ekits." + key + ".stages")) {
                for (String stageName : ekitsConfig.getConfigurationSection("ekits." + key + ".stages").getKeys(false)) {
                    EKit.KitStage stage = new EKit.KitStage(stageName);
                    
                    if (ekitsConfig.contains("ekits." + key + ".stages." + stageName + ".items")) {
                        for (String slotStr : ekitsConfig.getConfigurationSection("ekits." + key + ".stages." + stageName + ".items").getKeys(false)) {
                            try {
                                int slot = Integer.parseInt(slotStr);
                                ItemStack item = ekitsConfig.getItemStack("ekits." + key + ".stages." + stageName + ".items." + slot);
                                if (item != null) {
                                    stage.addItem(slot, item);
                                }
                            } catch (NumberFormatException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    
                    stage.setNextStage(ekitsConfig.getString("ekits." + key + ".stages." + stageName + ".nextStage"));
                    stage.setUnlockTime(ekitsConfig.getLong("ekits." + key + ".stages." + stageName + ".unlockTime", 0));
                    stages.put(stageName, stage);
                }
            }
            
            EKit ekit = new EKit(key, stages);
            ekits.put(key, ekit);
        }
    }
    
    public void loadPlayerStages() {
        if (!ekitsConfig.contains("playerStages")) {
            return;
        }
        
        for (String uuidStr : ekitsConfig.getConfigurationSection("playerStages").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                Map<String, String> stages = new HashMap<>();
                
                for (String kitName : ekitsConfig.getConfigurationSection("playerStages." + uuidStr).getKeys(false)) {
                    String stage = ekitsConfig.getString("playerStages." + uuidStr + "." + kitName);
                    stages.put(kitName, stage);
                }
                
                playerStages.put(uuid, stages);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
    }
    
    public void createEKit(String name) {
        EKit ekit = new EKit(name);
        EKit.KitStage firstStage = new EKit.KitStage("stage1");
        ekit.addStage("stage1", firstStage);
        ekits.put(name, ekit);
        saveEKits();
    }
    
    public void deleteEKit(String name) {
        ekits.remove(name);
        ekitsConfig.set("ekits." + name, null);
        saveEKits();
    }
    
    public EKit getEKit(String name) {
        return ekits.get(name);
    }
    
    public Map<String, EKit> getEKits() {
        return ekits;
    }
    
    public String getPlayerStage(UUID player, String kitName) {
        if (!playerStages.containsKey(player)) {
            return "stage1";
        }
        return playerStages.get(player).getOrDefault(kitName, "stage1");
    }
    
    public void setPlayerStage(UUID player, String kitName, String stage) {
        Map<String, String> stages = playerStages.computeIfAbsent(player, k -> new HashMap<>());
        stages.put(kitName, stage);
        
        ekitsConfig.set("playerStages." + player.toString() + "." + kitName, stage);
        try {
            ekitsConfig.save(ekitsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public boolean canUnlockNextStage(UUID player, String kitName, String currentStage) {
        EKit ekit = ekits.get(kitName);
        if (ekit == null) return false;
        
        EKit.KitStage stage = ekit.getStages().get(currentStage);
        if (stage == null) return false;
        
        if (stage.getNextStage() == null || stage.getNextStage().isEmpty()) return false;
        
        if (stage.getUnlockTime() == 0) return false;
        
        return System.currentTimeMillis() >= stage.getUnlockTime();
    }
    
    public void resetPlayerStages(UUID player) {
        playerStages.remove(player);
        ekitsConfig.set("playerStages." + player.toString(), null);
        try {
            ekitsConfig.save(ekitsFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
