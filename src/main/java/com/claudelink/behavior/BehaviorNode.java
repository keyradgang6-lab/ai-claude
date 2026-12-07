package com.claudelink.behavior;

import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;

/**
 * Base class for behavior tree nodes.
 * Returns SUCCESS, RUNNING, or FAILURE.
 */
public abstract class BehaviorNode {
    public enum Status { SUCCESS, RUNNING, FAILURE }

    protected MinecraftClient client;

    public BehaviorNode(MinecraftClient client) {
        this.client = client;
    }

    public abstract Status tick();

    public void reset() {}
}