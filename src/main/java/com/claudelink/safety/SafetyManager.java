package com.claudelink.safety;

import com.claudelink.ClaudelinkLog;
import com.claudelink.behavior.BehaviorNode;
import com.claudelink.mcp.tools.ChatTools;
import com.claudelink.mcp.tools.InventoryTools;
import com.claudelink.mcp.tools.MovementTools;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class SafetyManager extends BehaviorNode {
    private static SafetyManager instance;

    private enum Phase { NONE, EAT, HEAL, ESCAPE, WAIT, DONE }
    private Phase phase = Phase.NONE;
    private int waitTicks = 0;
    private double escapeX = 0, escapeY = 0, escapeZ = 0;

    private SafetyManager(MinecraftClient client) {
        super(client);
    }

    public static SafetyManager getInstance(MinecraftClient client) {
        if (instance == null) {
            instance = new SafetyManager(client);
        }
        return instance;
    }

    @Override
    public Status tick() {
        if (client.player == null) return Status.FAILURE;

        float health = client.player.getHealth();
        float maxHealth = client.player.getMaxHealth();
        int hunger = client.player.getHungerManager().getFoodLevel();

        // Determine if safety action needed
        boolean needEat = hunger < 6;
        boolean needHeal = health < maxHealth * 0.3; // Below 30%
        boolean criticalHealth = health < 4; // 2 hearts

        // Critical health - escape immediately
        if (criticalHealth) {
            phase = Phase.ESCAPE;
        } else if (needHeal && hasFood()) {
            phase = Phase.EAT;
        } else if (needEat && hasFood()) {
            phase = Phase.EAT;
        }

        switch (phase) {
            case NONE -> {
                return Status.FAILURE; // No safety action needed
            }
            case EAT -> {
                if (eatFood()) {
                    phase = Phase.WAIT;
                    waitTicks = 40; // Wait for food to take effect
                } else {
                    phase = Phase.DONE; // No food
                }
            }
            case HEAL -> {
                // Could use potions, golden apples, etc.
                phase = Phase.WAIT;
                waitTicks = 60;
            }
            case ESCAPE -> {
                // Move away from danger - simple: go up/back
                if (escapeX == 0) {
                    escapeX = client.player.getX() + (Math.random() - 0.5) * 20;
                    escapeY = client.player.getY() + 10; // Go up
                    escapeZ = client.player.getZ() + (Math.random() - 0.5) * 20;
                }
                MovementTools.moveTo(client, escapeX, escapeY, escapeZ);
                if (client.player.getPos().distanceTo(new net.minecraft.util.math.Vec3d(escapeX, escapeY, escapeZ)) < 3) {
                    phase = Phase.WAIT;
                    waitTicks = 100;
                }
            }
            case WAIT -> {
                waitTicks--;
                if (waitTicks <= 0) {
                    phase = Phase.DONE;
                }
            }
            case DONE -> {
                phase = Phase.NONE;
                escapeX = escapeY = escapeZ = 0;
                return Status.SUCCESS;
            }
        }
        return Status.RUNNING;
    }

    private boolean hasFood() {
        for (ItemStack stack : client.player.getInventory().main) {
            if (!stack.isEmpty() && stack.getItem().isFood()) {
                return true;
            }
        }
        return false;
    }

    private boolean eatFood() {
        // Find food in hotbar
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem().isFood()) {
                int prevSlot = client.player.getInventory().selectedSlot;
                client.player.getInventory().selectedSlot = i;
                ChatTools.sendCommand(client, "/eat"); // Or use item
                client.player.getInventory().selectedSlot = prevSlot;
                return true;
            }
        }
        return false;
    }

    @Override
    public void reset() {
        phase = Phase.NONE;
        waitTicks = 0;
        escapeX = escapeY = escapeZ = 0;
    }
}