# Setup Guide

## Installation

1. Build the plugin:
```bash
mvn clean package
```

2. Copy `target/CustomKits-1.0.0.jar` to your server's `plugins` folder

3. If you have Essentials installed:
   - All your Essentials kits will be automatically imported
   - The plugin will detect Essentials and override its `/kit` command
   - Your kits will appear in the new GUI!

4. Start your server

## Using with Essentials

The plugin is designed to work alongside Essentials:

- **On first load**: Automatically imports all kits from Essentials
- **Command override**: `/kit <name>` will use CustomKits instead of Essentials
- **GUI access**: `/kits` opens the visual kit browser
- **Backwards compatible**: All Essentials kits work exactly the same

## Example Usage

### Creating your first kit (Essentials-style)
```
/kit create starter
```
Then add items to your inventory and items to kit.

### Using kits
```
/kits           # Opens GUI
/kit starter    # Claims the "starter" kit directly
```

### Creating a Global Kit
```
/createegkit global
```

### Creating an Evolving Kit
```
/createegkit evolving
```

## Migration from Essentials

1. Install the plugin
2. Restart server
3. All Essentials kits are automatically imported
4. Players can now use `/kits` GUI or `/kit <name>` as before
5. Everything works the same, but with a pretty GUI!
