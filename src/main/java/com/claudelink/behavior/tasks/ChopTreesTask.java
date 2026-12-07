package com.claudelink.behavior.tasks;

import com.claudelink.ClaudelinkLog;
import com.claudelink.behavior.BehaviorNode;
import com.claudelink.executor.Humanizer;
import com.claudelink.mcp.tools.MovementTools;
import com.claudelink.mcp.tools.InteractionTools;
import com.claudelink.state.GameState;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class ChopTreesTask extends BehaviorNode {
    private enum Phase { FIND_TREE, MOVE_TO_TREE, CHOP, COLLECT, DONE }
    private Phase phase = Phase.FIND_TREE;
    private BlockPos treePos = null;
    private int chopTicks = 0;
    private int maxChopTicks = 0;

    public ChopTreesTask(MinecraftClient client) {
        super(client);
    }

    @Override
    public Status tick() {
        if (client.player == null || client.world == null) return Status.FAILURE;

        // Safety check - health/hunger
        if (client.player.getHealth() < 6 || client.player.getHungerManager().getFoodLevel() < 6) {
            return Status.FAILURE; // Let safety task handle
        }

        switch (phase) {
            case FIND_TREE -> {
                treePos = findNearestLog();
                if (treePos != null) {
                    ClaudelinkLog.info("Found tree at " + treePos);
                    phase = Phase.MOVE_TO_TREE;
                } else {
                    return Status.FAILURE; // No trees nearby
                }
            }
            case MOVE_TO_TREE -> {
                if (treePos == null) { phase = Phase.FIND_TREE; break; }

                double distance = client.player.getPos().distanceTo(Vec3d.ofCenter(treePos));
                if (distance < 3.0) {
                    // Close enough, start chopping
                    phase = Phase.CHOP;
                    maxChopTicks = 20 + (int)(Math.random() * 40); // 20-60 ticks
                    chopTicks = 0;
                } else {
                    // Move toward tree
                    MovementTools.moveTo(client,
                            treePos.getX() + 0.5,
                            treePos.getY(),
                            treePos.getZ() + 0.5);
                }
            }
            case CHOP -> {
                if (treePos == null) { phase = Phase.FIND_TREE; break; }

                // Look at tree
                MovementTools.lookAt(client,
                        treePos.getX() + 0.5,
                        treePos.getY() + 1,
                        treePos.getZ() + 0.5);

                // Attack (break block)
                InteractionTools.attack(client);

                chopTicks++;
                if (chopTicks >= maxChopTicks || client.world.getBlockState(treePos).isAir()) {
                    phase = Phase.COLLECT;
                }
            }
            case COLLECT -> {
                // Items should auto-collect, just wait a bit
                phase = Phase.DONE;
            }
            case DONE -> {
                phase = Phase.FIND_TREE;
                return Status.SUCCESS;
            }
        }
        return Status.RUNNING;
    }

    private BlockPos findNearestLog() {
        if (client.player == null || client.world == null) return null;

        BlockPos playerPos = client.player.getBlockPos();
        int range = 20;
        List<BlockPos> logs = new ArrayList<>();

        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -range; dz <= range; dz++) {
                    BlockPos pos = playerPos.add(dx, dy, dz);
                    Block block = client.world.getBlockState(pos).getBlock();
                    if (isLog(block)) {
                        logs.add(pos);
                    }
                }
            }
        }

        if (logs.isEmpty()) return null;

        // Find closest
        BlockPos closest = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : logs) {
            double dist = client.player.squaredDistanceTo(Vec3d.ofCenter(pos));
            if (dist < bestDist) {
                bestDist = dist;
                closest = pos;
            }
        }
        return closest;
    }

    private boolean isLog(Block block) {
        return block == Blocks.OAK_LOG || block == Blocks.SPRUCE_LOG ||
               block == Blocks.BIRCH_LOG || block == Blocks.JUNGLE_LOG ||
               block == Blocks.ACACIA_LOG || block == Blocks.DARK_OAK_LOG ||
               block == Blocks.MANGROVE_LOG || block == Blocks.CHERRY_LOG ||
               block == Blocks.BAMBOO_BLOCK ||
               block == Blocks.STRIPPED_OAK_LOG || block == Blocks.STRIPPED_SPRUCE_LOG ||
               block == Blocks.STRIPPED_BIRCH_LOG || block == Blocks.STRIPPED_JUNGLE_LOG ||
               block == Blocks.STRIPPED_ACACIA_LOG || block == Blocks.STRIPPED_DARK_OAK_LOG ||
               block == Blocks.STRIPPED_MANGROVE_LOG || block == Blocks.STRIPPED_CHERRY_LOG;
    }

    @Override
    public void reset() {
        phase = Phase.FIND_TREE;
        treePos = null;
        chopTicks = 0;
    }
}