package com.claudelink.behavior.tasks;

import com.claudelink.ClaudelinkLog;
import com.claudelink.behavior.BehaviorNode;
import com.claudelink.mcp.tools.ColdgameTools;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public class SellItemsTask extends BehaviorNode {
    private enum Phase { CHECK_INVENTORY, SELL_HAND, SELL_ALL, WAIT_COOLDOWN, DONE }
    private Phase phase = Phase.CHECK_INVENTORY;
    private int waitTicks = 0;

    public SellItemsTask(MinecraftClient client) {
        super(client);
    }

    @Override
    public Status tick() {
        if (client.player == null) return Status.FAILURE;

        switch (phase) {
            case CHECK_INVENTORY -> {
                // Check if inventory has sellable items
                boolean hasItems = false;
                for (ItemStack stack : client.player.getInventory().main) {
                    if (!stack.isEmpty() && isSellable(stack)) {
                        hasItems = true;
                        break;
                    }
                }

                if (hasItems) {
                    phase = Phase.SELL_ALL;
                } else {
                    return Status.FAILURE; // Nothing to sell
                }
            }
            case SELL_ALL -> {
                var result = ColdgameTools.sellAll(client);
                ClaudelinkLog.info("Sell all result: " + result);
                phase = Phase.WAIT_COOLDOWN;
                waitTicks = 10; // Wait for server response
            }
            case WAIT_COOLDOWN -> {
                waitTicks--;
                if (waitTicks <= 0) {
                    phase = Phase.DONE;
                }
            }
            case DONE -> {
                phase = Phase.CHECK_INVENTORY;
                return Status.SUCCESS;
            }
        }
        return Status.RUNNING;
    }

    private boolean isSellable(ItemStack stack) {
        // Most blocks/items are sellable on lifesteal servers
        // Exclude tools, armor, weapons
        String name = stack.getItem().toString().toLowerCase();
        return !name.contains("sword") && !name.contains("pickaxe") &&
               !name.contains("axe") && !name.contains("shovel") &&
               !name.contains("helmet") && !name.contains("chestplate") &&
               !name.contains("leggings") && !name.contains("boots") &&
               !name.contains("bow") && !name.contains("shield") &&
               !name.contains("fishing_rod") && !name.contains("shears");
    }

    @Override
    public void reset() {
        phase = Phase.CHECK_INVENTORY;
        waitTicks = 0;
    }
}