package com.claudelink.state;

import com.claudelink.executor.ActionExecutor;
import com.claudelink.executor.Humanizer;
import com.claudelink.mcp.McpServer;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Central game state tracking. Holds references to executor, humanizer,
 * and tracks player/world state for decision making.
 */
public class GameState {

    private static MinecraftClient client;
    private static ActionExecutor actionExecutor;
    private static Humanizer humanizer;
    private static McpServer mcpServer;
    private static boolean initialized = false;

    public static void init(MinecraftClient client, McpServer mcpServer) {
        GameState.client = client;
        GameState.mcpServer = mcpServer;
        actionExecutor = new ActionExecutor(client);
        humanizer = new Humanizer();
        initialized = true;

        // Register tick handler for action execution
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (initialized && actionExecutor != null) {
                actionExecutor.tick();
            }
        });
    }

    public static MinecraftClient getClient() { return client; }
    public static ActionExecutor getActionExecutor() { return actionExecutor; }
    public static Humanizer getHumanizer() { return humanizer; }
    public static McpServer getMcpServer() { return mcpServer; }
    public static boolean isInitialized() { return initialized; }

    // State tracking
    public static int ticksInGame = 0;
    public static long lastRtpTime = 0;
    public static long lastSellTime = 0;
    public static long lastEatTime = 0;
    public static int stuckCounter = 0;
    public static double lastX = 0, lastY = 0, lastZ = 0;
}