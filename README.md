# CustomKits - Minecraft 1.21 Plugin

A comprehensive kit management plugin with GUI support for regular kits, global kits, and evolving kits.

**IMPORTANT**: This plugin replaces EssentialsX kits and imports all existing kits automatically on first load!

## Features

- **Regular Kits**: Personal kits with cooldowns
- **Global Kits (GKits)**: Server-wide kits with cooldowns
- **Evolving Kits (EKits)**: Kits that evolve through stages over time
- **Beautiful GUI**: Clean interface with right-click preview
- **Cooldown System**: Customizable cooldown timers
- **Preview Mode**: Right-click any kit to see its contents

## Commands

### Player Commands
- `/kits` - Open the kits GUI
- `/kit <name>` - Claim a specific kit (replaces Essentials `/kit`)
- `/gkits` - Open the global kits GUI
- `/ekits` - Open evolving kits GUI

**Note**: The `/kit <name>` command will override Essentials' kit command when both plugins are installed.

### Admin Commands
- `/createkit <name>` - Create a new kit
- `/deletekit <name>` - Delete a kit
- `/createegkit <name>` - Create a new evolving kit
- `/deleteegkit <name>` - Delete an evolving kit

## Setup

1. Build the plugin:
```bash
mvn clean package
```

2. Copy the JAR from `target/CustomKits-1.0.0.jar` to your server's `plugins` folder

3. The plugin will create configuration files on first run

4. Create your first kit:
```
/createkit starter
```
Then put items in the kit and use `/createkit starter` to finish.

## Permissions

- `customkits.kits` - Open kits GUI (default: true)
- `customkits.kit.use` - Use regular kits (default: true)
- `customkits.gkit.use` - Use global kits (default: false)
- `customkits.ekits` - View evolving kits (default: false)
- `customkits.createkit` - Create kits (default: op)
- `customkits.deletekit` - Delete kits (default: op)
- `customkits.createegkit` - Create evolving kits (default: op)
- `customkits.deleteegkit` - Delete evolving kits (default: op)

## Usage

### Creating Regular Kits
1. Run `/createkit <name>` to create the kit
2. Items in your inventory will be added to the kit
3. Players can claim it via `/kits` GUI or `/kit <name>`

### Creating Evolving Kits
1. Run `/createegkit <name>` to create an evolving kit
2. Add stages with items at different intervals
3. Players progress through stages over time

### Using the GUI
- Left-click a kit to claim it
- Right-click a kit to preview its contents
- Each kit shows its display item in the GUI

## Configuration

Edit `config.yml` to customize cooldowns and GUI titles.
