package com.claudelink.mixin;

import com.claudelink.ClaudelinkLog;
import com.claudelink.state.GameState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to track player state changes.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin extends PlayerEntity {

    protected ClientPlayerEntityMixin(net.minecraft.world.World world) {
        super(world);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        if (GameState.isInitialized()) {
            GameState.ticksInGame++;

            // Track position for stuck detection
            double x = getX();
            double y = getY();
            double z = getZ();

            double dist = Math.sqrt(
                    Math.pow(x - GameState.lastX, 2) +
                    Math.pow(y - GameState.lastY, 2) +
                    Math.pow(z - GameState.lastZ, 2)
            );

            if (dist < 0.1) {
                GameState.stuckCounter++;
            } else {
                GameState.stuckCounter = 0;
            }

            GameState.lastX = x;
            GameState.lastY = y;
            GameState.lastZ = z;
        }
    }
}