package com.customkits.listeners;

import com.customkits.CustomKits;
import com.customkits.gui.KitGUI;
import com.customkits.managers.KitManager;
import com.customkits.managers.GKitManager;
import com.customkits.managers.EKitManager;
import com.customkits.models.Kit;
import com.customkits.models.GKit;
import com.customkits.models.EKit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class InventoryListener implements Listener {
    
    private CustomKits plugin;
    
    public InventoryListener(CustomKits plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().title().toString();
        
        boolean isKitGUI = title.contains("Available Kits") || title.contains("Global Kits") || title.contains("Evolving Kits") || title.contains("Preview");
        
        if (isKitGUI) {
            event.setCancelled(true);
            event.setResult(org.bukkit.event.Event.Result.DENY);
            
            if (event.getClickedInventory() == null || event.getClickedInventory().equals(player.getInventory())) {
                return;
            }
            
            if (title.contains("Preview")) {
                return;
            }
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == org.bukkit.Material.AIR) return;
            if (clicked.getItemMeta() == null) return;
            
            org.bukkit.Material material = clicked.getType();
            if (material == org.bukkit.Material.GRAY_STAINED_GLASS_PANE || material == org.bukkit.Material.BLUE_STAINED_GLASS_PANE || material == org.bukkit.Material.BLACK_STAINED_GLASS_PANE) {
                return;
            }
            
            boolean isCooldownItem = material == org.bukkit.Material.RED_STAINED_GLASS_PANE;
            
            String kitName = clicked.getItemMeta().getDisplayName().replace("§e", "").replace("§b", "").replace("§d", "").replace("§c", "").replace("§m", "").trim();
            
            if (kitName.isEmpty()) return;
            
            if (title.contains("Available Kits")) {
                Kit kit = plugin.getKitManager().getKit(kitName);
                if (kit != null) {
                    if (event.getClick() == ClickType.LEFT && !isCooldownItem) {
                        claimKit(player, kitName, 0);
                        player.closeInventory();
                    } else if (event.getClick() == ClickType.RIGHT) {
                        KitGUI gui = new KitGUI(plugin);
                        gui.openKitPreview(player, kitName, 0);
                    }
                } else {
                    player.sendMessage("§cKit not found: " + kitName);
                }
            } else if (title.contains("Global Kits")) {
                GKit gkit = plugin.getGKitManager().getGKit(kitName);
                if (gkit != null) {
                    if (event.getClick() == ClickType.LEFT && !isCooldownItem) {
                        claimGKit(player, kitName, 1);
                        player.closeInventory();
                    } else if (event.getClick() == ClickType.RIGHT) {
                        KitGUI gui = new KitGUI(plugin);
                        gui.openKitPreview(player, kitName, 1);
                    }
                } else {
                    player.sendMessage("§cGlobal Kit not found: " + kitName);
                }
            } else if (title.contains("Evolving Kits")) {
                EKit ekit = plugin.getEKitManager().getEKit(kitName);
                if (ekit != null) {
                    if (event.getClick() == ClickType.LEFT && !isCooldownItem) {
                        claimEKit(player, kitName);
                        player.closeInventory();
                    } else if (event.getClick() == ClickType.RIGHT) {
                        KitGUI gui = new KitGUI(plugin);
                        gui.openKitPreview(player, kitName, 2);
                    }
                } else {
                    player.sendMessage("§cEvolving Kit not found: " + kitName);
                }
            }
        }
    }
    
    private String stripColor(String text) {
        return text.replaceAll("§[0-9a-fk-or]", "");
    }
    
    private void claimKit(Player player, String kitName, int type) {
        KitManager kitManager = plugin.getKitManager();
        Kit kit = kitManager.getKit(kitName);
        
        if (kit == null) {
            player.sendMessage("§cKit not found: " + kitName);
            player.sendMessage("§7Available kits: " + String.join(", ", kitManager.getKits().keySet()));
            return;
        }
        
        if (kit.getItems().isEmpty()) {
            player.sendMessage("§cThis kit is empty!");
            return;
        }
        
        if (kitManager.hasCooldown(player.getUniqueId(), kitName)) {
            long remaining = kitManager.getRemainingCooldown(player.getUniqueId(), kitName);
            player.sendMessage("§cKit is on cooldown! (§f" + formatTime(remaining) + "§c remaining)");
            return;
        }
        
        giveKitItems(player, kit.getItems());
        kitManager.setCooldown(player.getUniqueId(), kitName);
        player.sendMessage("§aYou claimed the kit: §e" + kitName);
    }
    
    private void claimGKit(Player player, String kitName, int type) {
        GKitManager gkitManager = plugin.getGKitManager();
        GKit gkit = gkitManager.getGKit(kitName);
        
        if (gkit == null) {
            player.sendMessage("GKit not found!");
            return;
        }
        
        if (gkitManager.hasCooldown(player.getUniqueId(), kitName)) {
            long remaining = gkitManager.getRemainingCooldown(player.getUniqueId(), kitName);
            player.sendMessage("GKit is on cooldown! (" + formatTime(remaining) + " remaining)");
            return;
        }
        
        giveKitItems(player, gkit.getItems());
        gkitManager.setCooldown(player.getUniqueId(), kitName);
        player.sendMessage("You claimed the GKit: " + kitName);
    }
    
    private void claimEKit(Player player, String kitName) {
        EKitManager ekitManager = plugin.getEKitManager();
        EKit ekit = ekitManager.getEKit(kitName);
        
        if (ekit == null) {
            player.sendMessage("EKit not found!");
            return;
        }
        
        String currentStage = ekitManager.getPlayerStage(player.getUniqueId(), kitName);
        EKit.KitStage stage = ekit.getStages().get(currentStage);
        
        if (stage == null) {
            player.sendMessage("Invalid stage!");
            return;
        }
        
        if (ekitManager.canUnlockNextStage(player.getUniqueId(), kitName, currentStage)) {
            String nextStage = stage.getNextStage();
            if (nextStage != null && !nextStage.isEmpty()) {
                ekitManager.setPlayerStage(player.getUniqueId(), kitName, nextStage);
                player.sendMessage("EKit evolved! Now at stage: " + nextStage);
            }
            
            currentStage = ekitManager.getPlayerStage(player.getUniqueId(), kitName);
            stage = ekit.getStages().get(currentStage);
        }
        
        giveKitItems(player, stage.getItems());
        player.sendMessage("You claimed the EKit: " + kitName + " (Stage: " + currentStage + ")");
    }
    
    private void giveKitItems(Player player, Map<Integer, ItemStack> items) {
        int itemsAdded = 0;
        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            ItemStack item = entry.getValue();
            if (item != null && item.getType() != org.bukkit.Material.AIR) {
                player.getInventory().addItem(item.clone());
                itemsAdded++;
            }
        }
        
        if (itemsAdded == 0) {
            player.sendMessage("§cNo items were added to your inventory!");
        } else {
            player.sendMessage("§7Added §f" + itemsAdded + "§7 items to your inventory!");
        }
    }
    
    private String formatTime(long millis) {
        long seconds = millis / 1000;
        if (seconds < 60) return seconds + "s";
        long minutes = seconds / 60;
        long remainingSeconds = seconds % 60;
        if (minutes < 60) return minutes + "m " + remainingSeconds + "s";
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        return hours + "h " + remainingMinutes + "m";
    }
}
