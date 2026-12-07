package com.claudelink.executor;

import com.claudelink.ClaudelinkLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

/**
 * Humanizes player actions to avoid anti-cheat detection.
 * Adds random delays, look noise, micro-movements, etc.
 */
public class Humanizer {
    private final Random random = new Random();
    private long lastActionTime = 0;
    private double targetYaw = 0, targetPitch = 0;
    private double currentYaw = 0, currentPitch = 0;

    /** Add human-like delay before actions (50-200ms). */
    public long humanDelay() {
        long delay = 50 + random.nextInt(151); // 50-200ms
        lastActionTime = System.currentTimeMillis() + delay;
        return delay;
    }

    /** Smoothly rotate to look at target position. */
    public void humanizeLook(PlayerEntity player, double targetX, double targetY, double targetZ) {
        Vec3d playerPos = player.getPos();
        double dx = targetX - playerPos.x;
        double dy = targetY - (playerPos.y + player.getEyeHeight(player.getPose()));
        double dz = targetZ - playerPos.z;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance == 0) return;

        double yaw = Math.toDegrees(Math.atan2(dz, dx)) - 90;
        double pitch = -Math.toDegrees(Math.asin(dy / distance));

        targetYaw = normalizeAngle(yaw);
        targetPitch = Math.max(-90, Math.min(90, pitch));

        // Smooth rotation over 2-4 ticks
        smoothRotation(player);
    }

    /** Apply smooth rotation toward target. */
    private void smoothRotation(PlayerEntity player) {
        double yawDiff = angleDifference(targetYaw, currentYaw);
        double pitchDiff = targetPitch - currentPitch;

        // Max rotation per tick (human-like)
        double maxYawPerTick = 20 + random.nextDouble() * 20; // 20-40 deg/tick
        double maxPitchPerTick = 10 + random.nextDouble() * 10; // 10-20 deg/tick

        double yawStep = Math.max(-maxYawPerTick, Math.min(maxYawPerTick, yawDiff));
        double pitchStep = Math.max(-maxPitchPerTick, Math.min(maxPitchPerTick, pitchDiff));

        currentYaw += yawStep;
        currentPitch += pitchStep;

        player.setYaw((float) currentYaw);
        player.setPitch((float) currentPitch);
    }

    /** Humanize movement toward target - add noise, jumps, sprint toggles. */
    public void humanizeMovement(PlayerEntity player, double targetX, double targetY, double targetZ) {
        // Add slight look noise
        if (random.nextDouble() < 0.3) { // 30% chance per tick
            double noiseYaw = (random.nextDouble() - 0.5) * 4; // ±2 degrees
            double noisePitch = (random.nextDouble() - 0.5) * 2; // ±1 degree
            player.setYaw((float) (player.getYaw() + noiseYaw));
            player.setPitch((float) Math.max(-90, Math.min(90, player.getPitch() + noisePitch)));
        }

        // Random jump when moving on flat ground (10% chance)
        if (player.isOnGround() && !player.isSneaking() && random.nextDouble() < 0.1) {
            KeyBinding.setKeyPressed(MinecraftClient.getInstance().options.jumpKey, true);
            MinecraftClient.getInstance().execute(() ->
                    KeyBinding.setKeyPressed(MinecraftClient.getInstance().options.jumpKey, false)
            );
        }

        // Sprint toggling - don't sprint constantly
        if (player.isSprinting() && random.nextDouble() < 0.05) { // 5% chance to stop
            KeyBinding.setKeyPressed(MinecraftClient.getInstance().options.sprintKey, false);
        } else if (!player.isSprinting() && player.getVelocity().length() > 0.1 && random.nextDouble() < 0.3) {
            KeyBinding.setKeyPressed(MinecraftClient.getInstance().options.sprintKey, true);
        }
    }

    private double normalizeAngle(double angle) {
        while (angle <= -180) angle += 360;
        while (angle > 180) angle -= 360;
        return angle;
    }

    private double angleDifference(double target, double current) {
        double diff = target - current;
        while (diff <= -180) diff += 360;
        while (diff > 180) diff -= 360;
        return diff;
    }
}