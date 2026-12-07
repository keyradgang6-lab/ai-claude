package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.item.ItemStack;

import java.util.Map;

public class InteractionTools {

    public static Object attack(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.interactionManager == null) return Map.of("error", "No interaction manager");

        // Attack nearest entity or break block
        var hit = client.crosshairTarget;
        if (hit != null) {
            if (hit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult entityHit = (EntityHitResult) hit;
                client.interactionManager.attackEntity(client.player, entityHit.getEntity());
                return Map.of("success", true, "type", "entity", "entity", entityHit.getEntity().getName().getString());
            } else if (hit.getType() == HitResult.Type.BLOCK) {
                BlockHitResult blockHit = (BlockHitResult) hit;
                client.interactionManager.updateBlockBreakingProgress(blockHit.getBlockPos(), blockHit.getSide());
                return Map.of("success", true, "type", "block", "pos", blockHit.getBlockPos().toString());
            }
        }

        // Swing hand for visual
        client.player.swingHand(Hand.MAIN_HAND);
        return Map.of("success", true, "type", "air_swing");
    }

    public static Object use(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.interactionManager == null) return Map.of("error", "No interaction manager");

        // Use item (right-click)
        var hit = client.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            var result = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, blockHit);
            return Map.of("success", true, "result", result.toString());
        }

        // Use item in hand (eat, place, etc)
        var result = client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        return Map.of("success", true, "result", result.toString());
    }

    public static Object interact(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.interactionManager == null) return Map.of("error", "No interaction manager");

        // Generic interact - try block then item
        var hit = client.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            var result = client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, blockHit);
            return Map.of("success", true, "type", "block", "result", result.toString());
        }

        var result = client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
        return Map.of("success", true, "type", "item", "result", result.toString());
    }
}