package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import com.claudelink.executor.ActionExecutor;
import com.claudelink.executor.Humanizer;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.player.PlayerEntity;

import java.util.Map;

public class MovementTools {

    public static Object moveTo(MinecraftClient client, double targetX, double targetY, double targetZ) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.world == null) return Map.of("error", "No world");

        var executor = GameState.getActionExecutor();
        var humanizer = GameState.getHumanizer();

        double startX = client.player.getX();
        double startY = client.player.getY();
        double startZ = client.player.getZ();

        double distance = Math.sqrt(
                Math.pow(targetX - startX, 2) +
                Math.pow(targetY - startY, 2) +
                Math.pow(targetZ - startZ, 2)
        );

        // Queue humanized movement
        executor.queueAction(() -> {
            // For now, simple teleport-like movement with humanization
            // Real implementation would use pathfinder
            humanizer.humanizeMovement(client.player, targetX, targetY, targetZ);
        });

        return Map.of(
                "success", true,
                "distance", distance,
                "from", Map.of("x", startX, "y", startY, "z", startZ),
                "to", Map.of("x", targetX, "y", targetY, "z", targetZ)
        );
    }

    public static Object lookAt(MinecraftClient client, double targetX, double targetY, double targetZ) {
        if (client.player == null) return Map.of("error", "Not in game");

        var humanizer = GameState.getHumanizer();
        humanizer.humanizeLook(client.player, targetX, targetY, targetZ);

        return Map.of("success", true);
    }

    public static Object jump(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");

        KeyBinding.setKeyPressed(client.options.jumpKey, true);
        ClaudelinkLog.debug("Jump pressed");

        // Schedule release
        GameState.getActionExecutor().schedule(4, () ->
                KeyBinding.setKeyPressed(client.options.jumpKey, false)
        );

        return Map.of("success", true);
    }

    public static Object setSprint(MinecraftClient client, boolean on) {
        if (client.player == null) return Map.of("error", "Not in game");

        KeyBinding.setKeyPressed(client.options.sprintKey, on);
        ClaudelinkLog.debug("Sprint " + (on ? "on" : "off"));

        return Map.of("success", true, "sprint", on);
    }
}