package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ColdgameTools {

    // Cooldown tracking
    private static long lastRtp = 0;
    private static long lastSell = 0;

    public static Object executeCommand(MinecraftClient client, String command) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.getNetworkHandler() == null) return Map.of("error", "Not connected to server");

        // Ensure command starts with /
        if (!command.startsWith("/")) {
            command = "/" + command;
        }

        // Check cooldowns
        String lower = command.toLowerCase();
        long now = System.currentTimeMillis();

        if (lower.startsWith("/rtp")) {
            if (now - lastRtp < 30000) { // 30s cooldown
                return Map.of("success", false, "error", "RTP on cooldown", "remainingMs", 30000 - (now - lastRtp));
            }
            lastRtp = now;
        } else if (lower.startsWith("/sell")) {
            if (now - lastSell < 5000) { // 5s cooldown
                return Map.of("success", false, "error", "Sell on cooldown", "remainingMs", 5000 - (now - lastSell));
            }
            lastSell = now;
        }

        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket(command));
        ClaudelinkLog.debug("Sent coldgame command: " + command);

        return Map.of("success", true, "command", command);
    }

    public static Object rtp(MinecraftClient client) {
        return executeCommand(client, "/rtp");
    }

    public static Object sell(MinecraftClient client, String item) {
        String cmd = item != null && !item.isEmpty() ? "/sell " + item : "/sell";
        return executeCommand(client, cmd);
    }

    public static Object sellAll(MinecraftClient client) {
        return executeCommand(client, "/sell all");
    }

    public static Object ah(MinecraftClient client) {
        return executeCommand(client, "/ah");
    }

    public static Object order(MinecraftClient client) {
        return executeCommand(client, "/order");
    }

    public static Object poi(MinecraftClient client) {
        return executeCommand(client, "/poi");
    }

    public static Object home(MinecraftClient client) {
        return executeCommand(client, "/home");
    }

    public static Object spawn(MinecraftClient client) {
        return executeCommand(client, "/spawn");
    }

    public static Object tpa(MinecraftClient client, String player) {
        return executeCommand(client, "/tpa " + player);
    }

    public static Object balance(MinecraftClient client) {
        return executeCommand(client, "/bal");
    }
}