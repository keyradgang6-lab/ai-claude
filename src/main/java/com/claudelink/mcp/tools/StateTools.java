package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import com.claudelink.executor.ActionExecutor;
import com.claudelink.executor.Humanizer;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.*;
import java.util.stream.Collectors;

public class StateTools {

    public static Object getState(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.world == null) return Map.of("error", "No world");

        PlayerEntity player = client.player;

        // Position
        Vec3d pos = player.getPos();
        BlockPos blockPos = player.getBlockPos();

        // Health & hunger
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        int hunger = player.getHungerManager().getFoodLevel();
        float saturation = player.getHungerManager().getSaturationLevel();

        // Equipment
        var armor = new ArrayList<Map<String, Object>>();
        for (ItemStack stack : player.getArmorItems()) {
            if (!stack.isEmpty()) {
                armor.add(Map.of(
                        "item", stack.getItem().toString(),
                        "count", stack.getCount(),
                        "damage", stack.getDamage(),
                        "maxDamage", stack.getMaxDamage()
                ));
            }
        }

        // Main hand
        ItemStack mainHand = player.getMainHandStack();
        var mainHandInfo = mainHand.isEmpty() ? Map.<String, Object>of() : Map.of(
                "item", mainHand.getItem().toString(),
                "count", mainHand.getCount(),
                "damage", mainHand.getDamage(),
                "maxDamage", mainHand.getMaxDamage()
        );

        // Game mode
        String gameMode = player.isCreative() ? "creative" :
                player.isSpectator() ? "spectator" : "survival";

        // Inventory summary
        int itemCount = 0;
        int emptySlots = 0;
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isEmpty()) emptySlots++;
            else itemCount++;
        }

        return Map.of(
                "position", Map.of(
                        "x", pos.x,
                        "y", pos.y,
                        "z", pos.z,
                        "blockX", blockPos.getX(),
                        "blockY", blockPos.getY(),
                        "blockZ", blockPos.getZ(),
                        "yaw", player.getYaw(),
                        "pitch", player.getPitch()
                ),
                "health", Map.of(
                        "current", health,
                        "max", maxHealth,
                        "percentage", (int) (health / maxHealth * 100)
                ),
                "hunger", Map.of(
                        "level", hunger,
                        "max", 20,
                        "saturation", saturation
                ),
                "armor", armor,
                "mainHand", mainHandInfo,
                "gameMode", gameMode,
                "inventory", Map.of(
                        "items", itemCount,
                        "emptySlots", emptySlots,
                        "selectedSlot", player.getInventory().selectedSlot
                ),
                "onGround", player.isOnGround(),
                "sprinting", player.isSprinting(),
                "sneaking", player.isSneaking(),
                "inWater", player.isTouchingWater(),
                "inLava", player.isInLava()
        );
    }

    public static Object nearbyEntities(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.world == null) return Map.of("error", "No world");

        double range = 20.0;
        List<Map<String, Object>> entities = client.world.getEntities()
                .stream()
                .filter(e -> e != client.player)
                .filter(e -> e.squaredDistanceTo(client.player) <= range * range)
                .limit(50)
                .map(e -> Map.of(
                        "type", e.getType().toString(),
                        "name", e.getName().getString(),
                        "distance", Math.sqrt(e.squaredDistanceTo(client.player)),
                        "position", Map.of("x", e.getX(), "y", e.getY(), "z", e.getZ()),
                        "health", e.getHealth(),
                        "maxHealth", e.getMaxHealth()
                ))
                .collect(Collectors.toList());

        return Map.of("entities", entities, "count", entities.size());
    }
}