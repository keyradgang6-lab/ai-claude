package com.claudelink.mcp.tools;

import com.claudelink.ClaudelinkLog;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

import java.util.Map;
import java.util.List;

public class InventoryTools {

    public static Object openInventory(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");

        if (client.currentScreen == null) {
            client.setScreen(new InventoryScreen(client.player));
            return Map.of("success", true, "opened", "player_inventory");
        }
        return Map.of("success", false, "reason", "screen_already_open");
    }

    public static Object closeInventory(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");

        if (client.currentScreen instanceof InventoryScreen) {
            client.player.closeHandledScreen();
            return Map.of("success", true);
        }
        return Map.of("success", false, "reason", "inventory_not_open");
    }

    public static Object moveItem(MinecraftClient client, int fromSlot, int toSlot, int count) {
        if (client.player == null) return Map.of("error", "Not in game");
        if (client.interactionManager == null) return Map.of("error", "No interaction manager");
        if (client.currentScreen == null) return Map.of("error", "No screen open");

        // Click from slot, then click to slot
        // This is a simplified version - real implementation needs more care
        try {
            var screenHandler = client.player.currentScreenHandler;
            if (screenHandler == null) return Map.of("error", "No screen handler");

            // Pick up from source
            Slot from = screenHandler.getSlot(fromSlot);
            if (from != null && from.hasStack()) {
                ItemStack picked = from.getStack().copy();
                picked.setCount(Math.min(count, picked.getCount()));

                // Put into target
                Slot to = screenHandler.getSlot(toSlot);
                if (to != null && to.canInsert(picked)) {
                    // Simulate click
                    client.interactionManager.clickSlot(
                            screenHandler.syncId,
                            fromSlot,
                            0,
                            SlotActionType.PICKUP,
                            client.player
                    );
                    client.interactionManager.clickSlot(
                            screenHandler.syncId,
                            toSlot,
                            0,
                            SlotActionType.PICKUP,
                            client.player
                    );
                    return Map.of("success", true, "moved", count);
                }
            }
        } catch (Exception e) {
            ClaudelinkLog.error("Inventory move error: " + e);
        }

        return Map.of("success", false, "error", "Move failed");
    }

    public static Object getInventory(MinecraftClient client) {
        if (client.player == null) return Map.of("error", "Not in game");

        var inv = client.player.getInventory();
        var items = new java.util.ArrayList<Map<String, Object>>();

        // Main inventory (0-26: main, 27-35: hotbar, 36-39: armor, 40: offhand)
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty()) {
                items.add(Map.of(
                        "slot", i,
                        "item", stack.getItem().toString(),
                        "count", stack.getCount(),
                        "damage", stack.getDamage(),
                        "maxDamage", stack.getMaxDamage()
                ));
            }
        }

        return Map.of(
                "items", items,
                "selectedSlot", inv.selectedSlot
        );
    }
}