package com.customkits.commands;

import com.customkits.CustomKits;
import com.customkits.gui.KitGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class KitsCommand implements CommandExecutor {
    
    private CustomKits plugin;
    private KitGUI gui;
    
    public KitsCommand(CustomKits plugin) {
        this.plugin = plugin;
        this.gui = new KitGUI(plugin);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        
        switch (command.getName().toLowerCase()) {
            case "kits":
                gui.openKitsGUI(player);
                return true;
                
            case "kit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /kit <name>");
                    return true;
                }
                claimKit(player, args[0], 0);
                return true;
                
            case "createkit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /createkit <name>");
                    return true;
                }
                createKit(player, args[0]);
                return true;
                
            case "deletekit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /deletekit <name>");
                    return true;
                }
                deleteKit(player, args[0]);
                return true;
                
            case "gkit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /gkit <name>");
                    return true;
                }
                claimKit(player, args[0], 1);
                return true;
                
            case "gkits":
                gui.openGKitsGUI(player);
                return true;
                
            case "createegkit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /createegkit <name>");
                    return true;
                }
                createEKit(player, args[0]);
                return true;
                
            case "deleteegkit":
                if (args.length == 0) {
                    player.sendMessage("Usage: /deleteegkit <name>");
                    return true;
                }
                deleteEKit(player, args[0]);
                return true;
                
            case "ekits":
                gui.openEKitsGUI(player);
                return true;
                
            case "resetkits":
            case "resetkit":
                if (args.length == 0) {
                    resetAllKits(player, player.getUniqueId());
                } else {
                    resetAllKits(player, args[0]);
                }
                return true;
                
            case "kitadditems":
                if (args.length == 0) {
                    player.sendMessage("Usage: /kitadditems <name>");
                    return true;
                }
                addItemsToKit(player, args[0]);
                return true;
                
            case "gkitset":
                if (args.length == 0) {
                    player.sendMessage("Usage: /gkitset <name>");
                    return true;
                }
                addItemsToGKit(player, args[0]);
                return true;
                
            case "ekitset":
                if (args.length == 0) {
                    player.sendMessage("Usage: /ekitset <name>");
                    return true;
                }
                addItemsToEKit(player, args[0]);
                return true;
        }
        
        return true;
    }
    
    private void claimKit(Player player, String kitName, int type) {
        switch (type) {
            case 0:
                claimRegularKit(player, kitName);
                break;
            case 1:
                claimGKit(player, kitName);
                break;
        }
    }
    
    private void claimRegularKit(Player player, String kitName) {
        var kitManager = plugin.getKitManager();
        var kit = kitManager.getKit(kitName);
        
        if (kit == null) {
            player.sendMessage("Kit not found!");
            return;
        }
        
        if (!player.hasPermission("customkits.kit.use") && !player.hasPermission("customkits.kit." + kitName.toLowerCase()) && !player.hasPermission("customkits.*")) {
            player.sendMessage("§cYou don't have permission to use this kit!");
            return;
        }
        
        if (kitManager.hasCooldown(player.getUniqueId(), kitName)) {
            long remaining = kitManager.getRemainingCooldown(player.getUniqueId(), kitName);
            player.sendMessage("Kit is on cooldown! (" + formatTime(remaining) + " remaining)");
            return;
        }
        
        giveKitItems(player, kit.getItems());
        kitManager.setCooldown(player.getUniqueId(), kitName);
        player.sendMessage("You claimed the kit: " + kitName);
    }
    
    private void claimGKit(Player player, String kitName) {
        var gkitManager = plugin.getGKitManager();
        var gkit = gkitManager.getGKit(kitName);
        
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
    
    private void giveKitItems(Player player, Map<Integer, ItemStack> items) {
        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            ItemStack item = entry.getValue();
            if (item != null) {
                player.getInventory().addItem(item.clone());
            }
        }
    }
    
    private void createKit(Player player, String name) {
        if (!player.hasPermission("customkits.createkit")) {
            player.sendMessage("You don't have permission!");
            return;
        }
        
        if (plugin.getKitManager().getKit(name) != null) {
            player.sendMessage("§cKit already exists!");
            return;
        }
        
        plugin.getKitManager().createKit(name);
        player.sendMessage("§aCreated kit: §e" + name);
        player.sendMessage("§7Use §f/kitedit <name>§7 to add items to your kit!");
        player.sendMessage("§7Or put items in your inventory and run §f/kitadditems <name>§7!");
    }
    
    private void deleteKit(Player player, String name) {
        if (!player.hasPermission("customkits.deletekit")) {
            player.sendMessage("You don't have permission!");
            return;
        }
        
        plugin.getKitManager().deleteKit(name);
        player.sendMessage("Deleted kit: " + name);
    }
    
    private void createEKit(Player player, String name) {
        if (!player.hasPermission("customkits.createegkit")) {
            player.sendMessage("You don't have permission!");
            return;
        }
        
        if (plugin.getEKitManager().getEKit(name) != null) {
            player.sendMessage("EKit already exists!");
            return;
        }
        
        plugin.getEKitManager().createEKit(name);
        player.sendMessage("Created EKit: " + name + ". Now add items to it!");
    }
    
    private void deleteEKit(Player player, String name) {
        if (!player.hasPermission("customkits.deleteegkit")) {
            player.sendMessage("You don't have permission!");
            return;
        }
        
        plugin.getEKitManager().deleteEKit(name);
        player.sendMessage("Deleted EKit: " + name);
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
    
    private void resetAllKits(CommandSender sender, String targetName) {
        if (!sender.hasPermission("customkits.resetkits")) {
            sender.sendMessage("§cYou don't have permission!");
            return;
        }
        
        Player target = plugin.getServer().getPlayer(targetName);
        if (target == null) {
            sender.sendMessage("§cPlayer not found!");
            return;
        }
        
        plugin.getKitManager().resetCooldowns(target.getUniqueId());
        plugin.getGKitManager().resetCooldowns(target.getUniqueId());
        plugin.getEKitManager().resetPlayerStages(target.getUniqueId());
        
        sender.sendMessage("§aReset all kits for " + targetName);
        target.sendMessage("§aYour kit cooldowns have been reset!");
    }
    
    private void resetAllKits(CommandSender sender, java.util.UUID targetUuid) {
        resetAllKits(sender, plugin.getServer().getOfflinePlayer(targetUuid).getName());
    }
    
    private void addItemsToKit(Player player, String kitName) {
        if (!player.hasPermission("customkits.createkit")) {
            player.sendMessage("§cYou don't have permission!");
            return;
        }
        
        var kit = plugin.getKitManager().getKit(kitName);
        if (kit == null) {
            player.sendMessage("§cKit not found: " + kitName);
            return;
        }
        
        int slot = 0;
        int itemsAdded = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != org.bukkit.Material.AIR) {
                kit.addItem(slot, item.clone());
                itemsAdded++;
                slot++;
            }
        }
        
        if (itemsAdded > 0) {
            plugin.getKitManager().saveKits();
            player.sendMessage("§aAdded §f" + itemsAdded + " §aitems to kit: §e" + kitName);
        } else {
            player.sendMessage("§cYour inventory is empty!");
        }
    }
    
    private void addItemsToGKit(Player player, String gkitName) {
        if (!player.hasPermission("customkits.createkit")) {
            player.sendMessage("§cYou don't have permission!");
            return;
        }
        
        var gkit = plugin.getGKitManager().getGKit(gkitName);
        if (gkit == null) {
            player.sendMessage("§cGlobal Kit not found: " + gkitName + ". Create it with /creategkit first!");
            return;
        }
        
        int slot = 0;
        int itemsAdded = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != org.bukkit.Material.AIR) {
                gkit.addItem(slot, item.clone());
                itemsAdded++;
                slot++;
            }
        }
        
        if (itemsAdded > 0) {
            plugin.getGKitManager().saveGKits();
            player.sendMessage("§aAdded §f" + itemsAdded + " §aitems to global kit: §e" + gkitName);
        } else {
            player.sendMessage("§cYour inventory is empty!");
        }
    }
    
    private void addItemsToEKit(Player player, String ekitName) {
        if (!player.hasPermission("customkits.createegkit")) {
            player.sendMessage("§cYou don't have permission!");
            return;
        }
        
        var ekit = plugin.getEKitManager().getEKit(ekitName);
        if (ekit == null) {
            player.sendMessage("§cEvolving Kit not found: " + ekitName + ". Create it with /createegkit first!");
            return;
        }
        
        String stage = "stage1";
        var stageObj = ekit.getStages().get(stage);
        if (stageObj == null) {
            player.sendMessage("§cNo stage1 found!");
            return;
        }
        
        int slot = 0;
        int itemsAdded = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != org.bukkit.Material.AIR) {
                stageObj.addItem(slot, item.clone());
                itemsAdded++;
                slot++;
            }
        }
        
        if (itemsAdded > 0) {
            plugin.getEKitManager().saveEKits();
            player.sendMessage("§aAdded §f" + itemsAdded + " §aitems to evolving kit: §e" + ekitName + " §7(stage1)");
        } else {
            player.sendMessage("§cYour inventory is empty!");
        }
    }
    
    public KitGUI getGUI() {
        return gui;
    }
}
