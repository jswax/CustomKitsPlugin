package com.customkits.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class EKit {
    private String name;
    private Map<String, KitStage> stages;
    
    public EKit(String name) {
        this.name = name;
        this.stages = new HashMap<>();
    }
    
    public EKit(String name, Map<String, KitStage> stages) {
        this.name = name;
        this.stages = stages;
    }
    
    public String getName() {
        return name;
    }
    
    public Map<String, KitStage> getStages() {
        return stages;
    }
    
    public void addStage(String stageName, KitStage stage) {
        stages.put(stageName, stage);
    }
    
    public Material getDisplayItem() {
        return Material.BEACON;
    }
    
    public static class KitStage {
        private String stageName;
        private Map<Integer, ItemStack> items;
        private String nextStage;
        private long unlockTime;
        
        public KitStage(String stageName) {
            this.stageName = stageName;
            this.items = new HashMap<>();
            this.unlockTime = 0;
        }
        
        public String getStageName() {
            return stageName;
        }
        
        public Map<Integer, ItemStack> getItems() {
            return items;
        }
        
        public void addItem(int slot, ItemStack item) {
            items.put(slot, item);
        }
        
        public String getNextStage() {
            return nextStage;
        }
        
        public void setNextStage(String nextStage) {
            this.nextStage = nextStage;
        }
        
        public long getUnlockTime() {
            return unlockTime;
        }
        
        public void setUnlockTime(long unlockTime) {
            this.unlockTime = unlockTime;
        }
    }
}
