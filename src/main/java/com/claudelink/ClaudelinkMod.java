package com.claudelink;

import com.claudelink.mcp.McpServer;
import com.claudelink.state.GameState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

/**
 * Main mod entrypoint. Starts the MCP server on client side so Claude
 * can control the player through tool calls.
 */
public class ClaudelinkMod implements ClientModInitializer {

    public static ClaudelinkMod INSTANCE;
    public static final String MOD_ID = "claudelink";

    private McpServer mcpServer;
    private boolean initialized = false;

    @Override
    public void onInitializeClient() {
        INSTANCE = this;

        // Start MCP server on first client tick (when world is available)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!initialized) {
                initialized = true;
                startMcpServer(client);
            }
        });
    }

    private void startMcpServer(MinecraftClient client) {
        mcpServer = new McpServer(client);

        // Initialize game state with client and server
        GameState.init(client, mcpServer);

        Thread serverThread = new Thread(mcpServer::run, "Claudelink-MCP-Server");
        serverThread.setDaemon(true);
        serverThread.start();
        ClaudelinkLog.info("Claudelink MCP server started on stdio");
    }

    public McpServer getMcpServer() {
        return mcpServer;
    }

    public boolean isInitialized() {
        return initialized;
    }
}