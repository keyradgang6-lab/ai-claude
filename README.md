# Claudelink - Minecraft MCP Mod

A Fabric client-side mod for Minecraft 1.21.1 that hosts an MCP (Model Context Protocol) server, allowing Claude Code to control the player on coldgame.com lifesteal server.

## Features

- **MCP Server on stdio**: Claude Code connects directly to the mod
- **15+ Tools**: Movement, interaction, inventory, chat, state observation
- **Coldgame.com Integration**: `/rtp`, `/sell`, `/ah`, `/order`, `/poi`, `/bal`
- **Humanized Movement**: Random delays, look noise, jump/sprint toggling
- **Behavior Tree**: Automatic money-making (chop trees → sell → RTP → repeat)
- **Safety System**: Health/hunger monitoring, escape logic, eating

## Tools Exposed to Claude

| Tool | Description |
|------|-------------|
| `move_to` | Move to x,y,z with pathfinding |
| `look_at` | Smooth look at position |
| `jump` | Single jump |
| `sprint` | Toggle sprint |
| `attack` | Attack entity/break block |
| `use` | Use item (right-click) |
| `interact` | Interact with block/entity |
| `inventory_open` | Open inventory |
| `inventory_close` | Close inventory |
| `inventory_move` | Move item between slots |
| `chat_send` | Send chat message |
| `command` | Execute server command |
| `get_state` | Get player state (pos, health, inventory) |
| `nearby_entities` | List nearby entities |
| `execute_command` | Coldgame-specific commands |

## Installation

1. Install Fabric Loader 0.16+ for Minecraft 1.21.1
2. Place `claudelink-1.0.0.jar` in `mods/` folder
3. Launch Minecraft with Fabric profile
4. Join coldgame.com

## Connecting Claude Code

Add to your `.mcp.json` or Claude Code settings:

```json
{
  "mcpServers": {
    "claudelink": {
      "command": "java",
      "args": ["-jar", "path/to/claudelink-1.0.0.jar"],
      "env": {}
    }
  }
}
```

Or run the built mod directly - it speaks MCP over stdio.

## Building

```bash
./gradlew build
```

Output: `build/libs/claudelink-1.0.0.jar`

## Development

```bash
./gradlew runClient
```

## Behavior Tree (Auto Money Making)

The bot automatically rotates through:
1. **Safety** - Eat/heal if low health/hunger
2. **Sell** - `/sell all` when inventory full
3. **Chop Trees** - Find and chop logs
4. **RTP** - `/rtp` to new area when no trees

## Anti-Cheat Measures

- Random delays (50-200ms) between actions
- Smooth rotation (20-40°/tick yaw, 10-20°/tick pitch)
- Look noise (±2° yaw, ±1° pitch randomly)
- Occasional jumps (10% on flat ground)
- Sprint toggling (not constant)
- Human-like inventory management

## Commands for Testing

In Minecraft chat (when mod loaded):
- `/claudelink start` - Start auto money making
- `/claudelink stop` - Stop auto money making
- `/claudelink status` - Show current state

## License

MIT