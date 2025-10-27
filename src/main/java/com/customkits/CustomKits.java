package com.customkits;

import com.customkits.commands.KitsCommand;
import com.customkits.managers.KitManager;
import com.customkits.managers.GKitManager;
import com.customkits.managers.EKitManager;
import com.customkits.listeners.InventoryListener;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.Map;

public class CustomKits extends JavaPlugin {
    
    private KitManager kitManager;
    private GKitManager gkitManager;
    private EKitManager ekitManager;
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        
        kitManager = new KitManager(this);
        gkitManager = new GKitManager(this);
        ekitManager = new EKitManager(this);
        
        getServer().getPluginManager().registerEvents(new InventoryListener(this), this);
        
        getServer().getScheduler().runTaskLater(this, () -> {
            loadAllOnlinePlayers();
        }, 40L);
        
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            kitManager.unloadInactivePlayers();
        }, 6000L, 6000L);
        
        KitsCommand kitsCommand = new KitsCommand(this);
        getCommand("kits").setExecutor(kitsCommand);
        getCommand("kit").setExecutor(kitsCommand);
        getCommand("createkit").setExecutor(kitsCommand);
        getCommand("deletekit").setExecutor(kitsCommand);
        getCommand("gkit").setExecutor(kitsCommand);
        getCommand("createegkit").setExecutor(kitsCommand);
        getCommand("deleteegkit").setExecutor(kitsCommand);
        getCommand("ekits").setExecutor(kitsCommand);
        getCommand("gkits").setExecutor(kitsCommand);
        getCommand("resetkits").setExecutor(kitsCommand);
        getCommand("resetkit").setExecutor(kitsCommand);
        getCommand("kitadditems").setExecutor(kitsCommand);
        getCommand("gkitset").setExecutor(kitsCommand);
        getCommand("ekitset").setExecutor(kitsCommand);
        
        if (getServer().getPluginManager().getPlugin("Essentials") != null) {
            getLogger().info("Essentials detected! Commands will override Essentials kits.");
        }
        
        getLogger().info("CustomKits has been enabled!");
    }
    
    @Override
    public void onDisable() {
        if (kitManager != null) kitManager.saveKits();
        if (gkitManager != null) gkitManager.saveGKits();
        if (ekitManager != null) ekitManager.saveEKits();
        
        saveAllDataToTxt();
        
        getLogger().info("CustomKits has been disabled!");
    }
    
    private void saveAllDataToTxt() {
        try {
            File txtFile = new File(getDataFolder(), "kits_data.txt");
            java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(txtFile));
            
            writer.println("=== CustomKits Data Export ===");
            writer.println("Generated: " + new java.util.Date());
            writer.println();
            
            writer.println("=== Regular Kits ===");
            for (Map.Entry<String, com.customkits.models.Kit> entry : kitManager.getKits().entrySet()) {
                com.customkits.models.Kit kit = entry.getValue();
                writer.println("Kit: " + entry.getKey());
                writer.println("  Cooldown: " + (kit.getCooldown() / 1000) + " seconds");
                writer.println("  Items:");
                for (Map.Entry<Integer, org.bukkit.inventory.ItemStack> itemEntry : kit.getItems().entrySet()) {
                    org.bukkit.inventory.ItemStack item = itemEntry.getValue();
                    writer.println("    Slot " + itemEntry.getKey() + ": " + item.getType() + " x" + item.getAmount());
                }
                writer.println();
            }
            
            writer.println("=== Global Kits ===");
            for (Map.Entry<String, com.customkits.models.GKit> entry : gkitManager.getGKits().entrySet()) {
                com.customkits.models.GKit gkit = entry.getValue();
                writer.println("GKit: " + entry.getKey());
                writer.println("  Cooldown: " + (gkit.getCooldown() / 1000) + " seconds");
                writer.println("  Items:");
                for (Map.Entry<Integer, org.bukkit.inventory.ItemStack> itemEntry : gkit.getItems().entrySet()) {
                    org.bukkit.inventory.ItemStack item = itemEntry.getValue();
                    writer.println("    Slot " + itemEntry.getKey() + ": " + item.getType() + " x" + item.getAmount());
                }
                writer.println();
            }
            
            writer.println("=== Evolving Kits ===");
            for (Map.Entry<String, com.customkits.models.EKit> entry : ekitManager.getEKits().entrySet()) {
                com.customkits.models.EKit ekit = entry.getValue();
                writer.println("EKit: " + entry.getKey());
                writer.println("  Stages:");
                for (Map.Entry<String, com.customkits.models.EKit.KitStage> stageEntry : ekit.getStages().entrySet()) {
                    writer.println("    Stage: " + stageEntry.getKey());
                    writer.println("      Items:");
                    for (Map.Entry<Integer, org.bukkit.inventory.ItemStack> itemEntry : stageEntry.getValue().getItems().entrySet()) {
                        org.bukkit.inventory.ItemStack item = itemEntry.getValue();
                        writer.println("        Slot " + itemEntry.getKey() + ": " + item.getType() + " x" + item.getAmount());
                    }
                }
                writer.println();
            }
            
            writer.println("=== Player Cooldowns ===");
            for (Map.Entry<java.util.UUID, Map<String, Long>> entry : kitManager.getCooldowns().entrySet()) {
                writer.println("Player UUID: " + entry.getKey());
                for (Map.Entry<String, Long> cdEntry : entry.getValue().entrySet()) {
                    long remaining = kitManager.getRemainingCooldown(entry.getKey(), cdEntry.getKey());
                    writer.println("  Kit '" + cdEntry.getKey() + "': " + (remaining / 1000) + " seconds remaining");
                }
                writer.println();
            }
            
            writer.close();
            getLogger().info("Saved all kit data to kits_data.txt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public KitManager getKitManager() {
        return kitManager;
    }
    
    public GKitManager getGKitManager() {
        return gkitManager;
    }
    
    public EKitManager getEKitManager() {
        return ekitManager;
    }
    
    private void loadAllOnlinePlayers() {
        int count = 0;
        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
            kitManager.loadPlayerCooldowns(player.getUniqueId());
            count++;
        }
        getLogger().info("Loaded cooldowns for " + count + " online players");
    }
}
