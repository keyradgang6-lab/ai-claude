package com.claudelink;

import com.claudelink.behavior.TaskManager;
import com.claudelink.mcp.McpServer;
import com.claudelink.state.GameState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

/**
 * Client-side entrypoint. Initializes game state and starts task manager.
 */
public class ClaudelinkClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // GameState will be initialized by ClaudelinkMod when MCP server starts
        // But we also need to hook into tick for task manager
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ClaudelinkMod.INSTANCE != null && ClaudelinkMod.INSTANCE.isInitialized()) {
                if (GameState.isInitialized()) {
                    TaskManager.getInstance(client).start();
                }
            }
        });

        ClaudelinkLog.info("Claudelink client initialized");
    }
}