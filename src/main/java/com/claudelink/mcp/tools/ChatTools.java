package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;

import java.util.Map;

public class ChatTools {

    public static Object sendChat(MinecraftClient client, String message) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.getNetworkHandler() == null) return Map.of("error", "Not connected to server");

        // Send chat message
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket(message));
        ClaudelinkLog.debug("Sent chat: " + message);

        return Map.of("success", true, "message", message);
    }

    public static Object sendCommand(MinecraftClient client, String command) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.getNetworkHandler() == null) return Map.of("error", "Not connected to server");

        // Ensure command starts with /
        if (!command.startsWith("/")) {
            command = "/" + command;
        }

        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket(command));
        ClaudelinkLog.debug("Sent command: " + command);

        return Map.of("success", true, "command", command);
    }
}