package com.claudelink.behavior;

import com.claudelink.ClaudelinkLog;
import com.claudelink.behavior.tasks.ChopTreesTask;
import com.claudelink.behavior.tasks.RtpTask;
import com.claudelink.behavior.tasks.SellItemsTask;
import com.claudelink.safety.SafetyManager;
import com.claudelink.state.GameState;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Main task manager - runs the behavior tree every tick.
 * Rotates between money-making activities.
 */
public class TaskManager {
    private static TaskManager instance;
    private final MinecraftClient client;
    private BehaviorNode root;
    private boolean running = false;

    private TaskManager(MinecraftClient client) {
        this.client = client;
        buildBehaviorTree();
    }

    public static TaskManager getInstance(MinecraftClient client) {
        if (instance == null) {
            instance = new TaskManager(client);
        }
        return instance;
    }

    private void buildBehaviorTree() {
        // Priority: Safety > Sell > Chop > RTP
        root = new SelectorNode(client, List.of(
                SafetyManager.getInstance(client),      // Health/hunger safety first
                new SellItemsTask(client),              // Sell when inventory full
                new ChopTreesTask(client),              // Chop trees for logs
                new RtpTask(client)                     // RTP to new area when stuck
        ));
    }

    public void start() {
        if (running) return;
        running = true;

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (running && root != null) {
                root.tick();
            }
        });

        ClaudelinkLog.info("Task manager started");
    }

    public void stop() {
        running = false;
        if (root != null) root.reset();
        ClaudelinkLog.info("Task manager stopped");
    }

    public boolean isRunning() { return running; }
}