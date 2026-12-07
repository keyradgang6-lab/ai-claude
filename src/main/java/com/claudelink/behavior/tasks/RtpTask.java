package com.claudelink.behavior.tasks;

import com.claudelink.ClaudelinkLog;
import com.claudelink.behavior.BehaviorNode;
import com.claudelink.mcp.tools.ColdgameTools;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;

public class RtpTask extends BehaviorNode {
    private enum Phase { EXECUTE_RTP, WAIT_TELEPORT, SETTLE, DONE }
    private Phase phase = Phase.EXECUTE_RTP;
    private int waitTicks = 0;
    private double lastX = 0, lastY = 0, lastZ = 0;

    public RtpTask(MinecraftClient client) {
        super(client);
    }

    @Override
    public Status tick() {
        if (client.player == null) return Status.FAILURE;

        switch (phase) {
            case EXECUTE_RTP -> {
                var result = ColdgameTools.rtp(client);
                ClaudelinkLog.info("RTP result: " + result);
                phase = Phase.WAIT_TELEPORT;
                waitTicks = 100; // Wait up to 5 seconds for teleport
                lastX = client.player.getX();
                lastY = client.player.getY();
                lastZ = client.player.getZ();
            }
            case WAIT_TELEPORT -> {
                waitTicks--;
                // Check if position changed significantly
                double dist = Math.sqrt(
                        Math.pow(client.player.getX() - lastX, 2) +
                        Math.pow(client.player.getY() - lastY, 2) +
                        Math.pow(client.player.getZ() - lastZ, 2)
                );
                if (dist > 10) {
                    phase = Phase.SETTLE;
                    waitTicks = 20; // Let chunks load
                } else if (waitTicks <= 0) {
                    return Status.FAILURE; // RTP failed or timed out
                }
            }
            case SETTLE -> {
                waitTicks--;
                if (waitTicks <= 0) {
                    phase = Phase.DONE;
                }
            }
            case DONE -> {
                phase = Phase.EXECUTE_RTP;
                return Status.SUCCESS;
            }
        }
        return Status.RUNNING;
    }

    @Override
    public void reset() {
        phase = Phase.EXECUTE_RTP;
        waitTicks = 0;
    }
}