package com.claudelink.mcp;

import com.claudelink.ClaudelinkLog;
import com.claudelink.mcp.protocol.Tool;
import com.claudelink.mcp.protocol.ToolCallParams;
import com.claudelink.mcp.tools.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.function.Function;

/**
 * Central registry for all MCP tools exposed to Claude.
 * Maps tool names to callable implementations.
 */
public class ToolRegistry {
    private final MinecraftClient client;
    private final Map<String, Tool> tools;
    private final Map<String, Function<ToolCallParams, Object>> handlers;
    private final ObjectMapper mapper;

    public ToolRegistry(MinecraftClient client) {
        this.client = client;
        this.tools = new LinkedHashMap<>();
        this.handlers = new LinkedHashMap<>();
        this.mapper = new ObjectMapper();
        registerTools();
    }

    private void registerTool(String name, String description, Function<ToolCallParams, Object> handler) {
        tools.put(name, new Tool(name, description));
        handlers.put(name, handler);
    }

    private void registerTools() {
        // Movement tools
        registerTool("move_to", "Move player to x,y,z location with humanized pathfinding",
                params -> handleMoveTo(params));
        registerTool("look_at", "Look at x,y,z position with smooth rotation",
                params -> handleLookAt(params));
        registerTool("jump", "Make player jump (single jump)",
                params -> handleJump(params));
        registerTool("sprint", "Toggle sprint on/off",
                params -> handleSprint(params));

        // Interaction tools
        registerTool("attack", "Attack nearest entity",
                params -> handleAttack(params));
        registerTool("use", "Use held item (right-click action)",
                params -> handleUse(params));
        registerTool("interact", "Interact with block/entity",
                params -> handleInteract(params));

        // Inventory tools
        registerTool("inventory_open", "Open inventory GUI",
                params -> handleInventoryOpen(params));
        registerTool("inventory_close", "Close inventory GUI",
                params -> handleInventoryClose(params));
        registerTool("inventory_move", "Move item in inventory",
                params -> handleInventoryMove(params));

        // Chat/communication
        registerTool("chat_send", "Send chat message to server",
                params -> handleChatSend(params));
        registerTool("command", "Execute server command (e.g. /rtp /sell)",
                params -> handleCommand(params));

        // State observation
        registerTool("get_state", "Get current player state (pos, health, hunger, inventory)",
                params -> handleGetState(params));
        registerTool("nearby_entities", "List entities near player",
                params -> handleNearbyEntities(params));

        // Coldgame specific
        registerTool("execute_command", "Execute coldgame-specific command (/ah, /order, /poi, /rtp, /sell)",
                params -> handleExecuteCommand(params));
    }

    public List<Tool> listTools() {
        return List.copyOf(tools.values());
    }

    public Object callTool(String toolName, Object arguments) {
        var handler = handlers.get(toolName);
        if (handler == null) {
            return Map.of("error", "Unknown tool: " + toolName, "code", -32601);
        }
        try {
            ToolCallParams params;
            if (arguments == null) {
                params = new ToolCallParams();
            } else if (arguments instanceof ToolCallParams) {
                params = (ToolCallParams) arguments;
            } else {
                params = mapper.convertValue(arguments, ToolCallParams.class);
            }
            return handler.apply(params);
        } catch (Exception e) {
            return Map.of("error", "Error calling " + toolName + ": " + e.getMessage(), "code", -32603);
        }
    }

    // Movement handlers
    private Object handleMoveTo(ToolCallParams params) {
        var args = params.getArguments();
        if (args instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) args;
            double x = ((Number) map.getOrDefault("x", 0.0)).doubleValue();
            double y = ((Number) map.getOrDefault("y", 0.0)).doubleValue();
            double z = ((Number) map.getOrDefault("z", 0.0)).doubleValue();
            return MovementTools.moveTo(client, x, y, z);
        }
        return Map.of("error", "Invalid args for move_to");
    }

    private Object handleLookAt(ToolCallParams params) {
        var args = params.getArguments();
        if (args instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) args;
            double x = ((Number) map.getOrDefault("x", 0.0)).doubleValue();
            double y = ((Number) map.getOrDefault("y", 0.0)).doubleValue();
            double z = ((Number) map.getOrDefault("z", 0.0)).doubleValue();
            return MovementTools.lookAt(client, x, y, z);
        }
        return Map.of("error", "Invalid args for look_at");
    }

    private Object handleJump(ToolCallParams params) {
        return MovementTools.jump(client);
    }

    private Object handleSprint(ToolCallParams params) {
        var args = params.getArguments();
        boolean on = args instanceof Map ? (boolean) ((Map<?, ?>) args).getOrDefault("on", true) : true;
        return MovementTools.setSprint(client, on);
    }

    // Interaction handlers
    private Object handleAttack(ToolCallParams params) {
        return InteractionTools.attack(client);
    }

    private Object handleUse(ToolCallParams params) {
        return InteractionTools.use(client);
    }

    private Object handleInteract(ToolCallParams params) {
        return InteractionTools.interact(client);
    }

    // Inventory handlers
    private Object handleInventoryOpen(ToolCallParams params) {
        return InventoryTools.openInventory(client);
    }

    private Object handleInventoryClose(ToolCallParams params) {
        return InventoryTools.closeInventory(client);
    }

    private Object handleInventoryMove(ToolCallParams params) {
        var args = params.getArguments();
        if (args instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) args;
            int from = ((Number) map.getOrDefault("from", 0)).intValue();
            int to = ((Number) map.getOrDefault("to", 0)).intValue();
            int count = ((Number) map.getOrDefault("count", 1)).intValue();
            return InventoryTools.moveItem(client, from, to, count);
        }
        return Map.of("error", "Invalid args for inventory_move");
    }

    // Chat/Command handlers
    private Object handleChatSend(ToolCallParams params) {
        var args = params.getArguments();
        String msg = args instanceof Map ? (String) ((Map<?, ?>) args).get("message") : (String) args;
        return ChatTools.sendChat(client, msg);
    }

    private Object handleCommand(ToolCallParams params) {
        var args = params.getArguments();
        String cmd = args instanceof Map ? (String) ((Map<?, ?>) args).get("command") : (String) args;
        return ChatTools.sendCommand(client, cmd);
    }

    // State handlers
    private Object handleGetState(ToolCallParams params) {
        return StateTools.getState(client);
    }

    private Object handleNearbyEntities(ToolCallParams params) {
        return StateTools.nearbyEntities(client);
    }

    private Object handleExecuteCommand(ToolCallParams params) {
        var args = params.getArguments();
        String cmd = args instanceof Map ? (String) ((Map<?, ?>) args).get("command") : (String) args;
        return ColdgameTools.executeCommand(client, cmd);
    }
}