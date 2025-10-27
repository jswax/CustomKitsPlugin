package com.customkits.gui;

import com.customkits.CustomKits;
import com.customkits.models.Kit;
import com.customkits.models.GKit;
import com.customkits.models.EKit;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KitGUI {
    
    private CustomKits plugin;
    private static final int[] KIT_SLOTS = {
        20, 21, 22, 23, 24,
        29, 30, 31, 32, 33,
        38, 39, 40, 41, 42
    };
    
    public KitGUI(CustomKits plugin) {
        this.plugin = plugin;
    }
    
    public void openKitsGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("§8Available Kits"));
        
        fillBorder(inv);
        
        List<String> kitNames = new ArrayList<>(plugin.getKitManager().getKits().keySet());
        
        for (int i = 0; i < KIT_SLOTS.length && i < kitNames.size(); i++) {
            String kitName = kitNames.get(i);
            Kit kit = plugin.getKitManager().getKit(kitName);
            
            if (kit == null) continue;
            
            boolean onCooldown = plugin.getKitManager().hasCooldown(player.getUniqueId(), kitName);
            
            ItemStack displayItem;
            ItemMeta meta;
            
            if (onCooldown) {
                displayItem = new ItemStack(org.bukkit.Material.RED_STAINED_GLASS_PANE);
                meta = displayItem.getItemMeta();
                
                if (meta != null) {
                    long remaining = plugin.getKitManager().getRemainingCooldown(player.getUniqueId(), kitName);
                    meta.setDisplayName("§c§m" + kitName);
                    meta.setLore(java.util.Arrays.asList(
                        org.bukkit.ChatColor.GRAY + "§cThis kit is on cooldown!",
                        "",
                        org.bukkit.ChatColor.RED + "Time remaining: §f" + formatCooldown(remaining)
                    ));
                }
            } else {
                displayItem = new ItemStack(kit.getDisplayItem());
                meta = displayItem.getItemMeta();
                
                if (meta != null) {
                    meta.displayName(Component.text("§e" + kitName));
                    meta.setDisplayName("§e" + kitName);
                    meta.setLore(java.util.Arrays.asList(
                        org.bukkit.ChatColor.GRAY + "Click to claim this kit",
                        "",
                        org.bukkit.ChatColor.GRAY + "Left-Click §8» §aClaim Kit",
                        org.bukkit.ChatColor.GRAY + "Right-Click §8» §ePreview Contents"
                    ));
                }
            }
            
            if (meta != null) {
                displayItem.setItemMeta(meta);
                inv.setItem(KIT_SLOTS[i], displayItem);
            }
        }
        
        player.openInventory(inv);
    }
    
    private String getKitName(Kit kit) {
        for (Map.Entry<String, Kit> entry : plugin.getKitManager().getKits().entrySet()) {
            if (entry.getValue() == kit) {
                return entry.getKey();
            }
        }
        return "Unknown";
    }
    
    public void openGKitsGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("§8Global Kits"));
        
        fillBorder(inv);
        
        List<GKit> gkitList = new ArrayList<>(plugin.getGKitManager().getGKits().values());
        
        for (int i = 0; i < KIT_SLOTS.length && i < gkitList.size(); i++) {
            GKit gkit = gkitList.get(i);
            ItemStack displayItem = new ItemStack(gkit.getDisplayItem());
            ItemMeta meta = displayItem.getItemMeta();
            
            if (meta != null) {
                meta.displayName(Component.text("§b" + getGKitName(gkit)));
                
                List<Component> lore = new ArrayList<>();
                lore.add(Component.text("§7Global kit - all players can claim"));
                lore.add(Component.text(""));
                lore.add(Component.text("§7Left-Click §8» §aClaim Kit"));
                lore.add(Component.text("§7Right-Click §8» §ePreview Contents"));
                
                long cooldown = gkit.getCooldown();
                if (cooldown > 0) {
                    lore.add(Component.text(""));
                    lore.add(Component.text("§7Cooldown: §f" + formatCooldown(cooldown)));
                }
                
                meta.lore(lore);
                displayItem.setItemMeta(meta);
                
                inv.setItem(KIT_SLOTS[i], displayItem);
            }
        }
        
        player.openInventory(inv);
    }
    
    public void openEKitsGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, Component.text("§8Evolving Kits"));
        
        fillBorder(inv);
        
        List<EKit> ekitList = new ArrayList<>(plugin.getEKitManager().getEKits().values());
        
        for (int i = 0; i < KIT_SLOTS.length && i < ekitList.size(); i++) {
            EKit ekit = ekitList.get(i);
            ItemStack displayItem = new ItemStack(ekit.getDisplayItem());
            ItemMeta meta = displayItem.getItemMeta();
            
            if (meta != null) {
                meta.displayName(Component.text("§d" + getEKitName(ekit)));
                
                List<Component> lore = new ArrayList<>();
                lore.add(Component.text("§7This kit evolves over time"));
                lore.add(Component.text(""));
                lore.add(Component.text("§7Left-Click §8» §aClaim Kit"));
                lore.add(Component.text("§7Right-Click §8» §ePreview Contents"));
                
                meta.lore(lore);
                displayItem.setItemMeta(meta);
                
                inv.setItem(KIT_SLOTS[i], displayItem);
            }
        }
        
        player.openInventory(inv);
    }
    
    private String getGKitName(GKit gkit) {
        for (Map.Entry<String, GKit> entry : plugin.getGKitManager().getGKits().entrySet()) {
            if (entry.getValue() == gkit) {
                return entry.getKey();
            }
        }
        return "Unknown";
    }
    
    private String getEKitName(EKit ekit) {
        for (Map.Entry<String, EKit> entry : plugin.getEKitManager().getEKits().entrySet()) {
            if (entry.getValue() == ekit) {
                return entry.getKey();
            }
        }
        return "Unknown";
    }
    
    public void openKitPreview(Player player, String kitName, int type) {
        Inventory inv = null;
        
        switch (type) {
            case 0:
                Kit kit = plugin.getKitManager().getKit(kitName);
                if (kit != null) {
                    inv = Bukkit.createInventory(null, 54, Component.text("§8Preview: " + kitName));
                    fillPreviewBorder(inv);
                    
                    for (Map.Entry<Integer, ItemStack> entry : kit.getItems().entrySet()) {
                        ItemStack item = entry.getValue().clone();
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.displayName(meta.displayName());
                            item.setItemMeta(meta);
                        }
                        inv.setItem(entry.getKey(), item);
                    }
                }
                break;
            case 1:
                GKit gkit = plugin.getGKitManager().getGKit(kitName);
                if (gkit != null) {
                    inv = Bukkit.createInventory(null, 54, Component.text("§8Preview: " + kitName));
                    fillPreviewBorder(inv);
                    
                    for (Map.Entry<Integer, ItemStack> entry : gkit.getItems().entrySet()) {
                        ItemStack item = entry.getValue().clone();
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.displayName(meta.displayName());
                            item.setItemMeta(meta);
                        }
                        inv.setItem(entry.getKey(), item);
                    }
                }
                break;
            case 2:
                EKit ekit = plugin.getEKitManager().getEKit(kitName);
                if (ekit != null) {
                    String stage = plugin.getEKitManager().getPlayerStage(player.getUniqueId(), kitName);
                    EKit.KitStage kitStage = ekit.getStages().get(stage);
                    
                    if (kitStage != null) {
                        inv = Bukkit.createInventory(null, 54, Component.text("§8Preview: " + kitName + " §7(" + stage + ")"));
                        fillPreviewBorder(inv);
                        
                        for (Map.Entry<Integer, ItemStack> entry : kitStage.getItems().entrySet()) {
                            ItemStack item = entry.getValue().clone();
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                meta.displayName(meta.displayName());
                                item.setItemMeta(meta);
                            }
                            inv.setItem(entry.getKey(), item);
                        }
                    }
                }
                break;
        }
        
        if (inv != null) {
            player.openInventory(inv);
        }
    }
    
    private void fillBorder(Inventory inv) {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta paneMeta = pane.getItemMeta();
        paneMeta.displayName(Component.text(" "));
        pane.setItemMeta(paneMeta);
        
        int[] borderSlots = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        
        for (int slot : borderSlots) {
            inv.setItem(slot, pane);
        }
        
        ItemStack corner = new ItemStack(Material.BLUE_STAINED_GLASS_PANE);
        ItemMeta cornerMeta = corner.getItemMeta();
        cornerMeta.displayName(Component.text(" "));
        corner.setItemMeta(cornerMeta);
        
        inv.setItem(4, corner);
        inv.setItem(4, corner);
    }
    
    private void fillPreviewBorder(Inventory inv) {
        ItemStack pane = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta paneMeta = pane.getItemMeta();
        paneMeta.displayName(Component.text(" "));
        pane.setItemMeta(paneMeta);
        
        int[] borderSlots = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        
        for (int slot : borderSlots) {
            inv.setItem(slot, pane);
        }
    }
    
    private String formatCooldown(long millis) {
        long totalSeconds = millis / 1000;
        
        if (totalSeconds < 60) {
            return totalSeconds + "s";
        }
        
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        } else {
            return String.format("%dm %ds", minutes, seconds);
        }
    }
}
