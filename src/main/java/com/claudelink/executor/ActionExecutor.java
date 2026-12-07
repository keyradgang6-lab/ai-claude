package com.claudelink.executor;

import com.claudelink.ClaudelinkLog;
import net.minecraft.client.MinecraftClient;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;

/**
 * Action executor queue. Actions are added to a queue and executed
 * with humanized timing on the client thread.
 */
public class ActionExecutor {
    private final MinecraftClient client;
    private final Queue<Runnable> actionQueue = new ConcurrentLinkedQueue<>();
    private final Queue<ScheduledAction> scheduledActions = new ConcurrentLinkedQueue<>();
    private long currentTick = 0;

    public ActionExecutor(MinecraftClient client) {
        this.client = client;
    }

    /** Add an action to execute on next available tick. */
    public void queueAction(Runnable action) {
        actionQueue.offer(action);
    }

    /** Schedule an action to run after delay ticks. */
    public void schedule(long delayTicks, Runnable action) {
        long executeAt = currentTick + delayTicks;
        scheduledActions.offer(new ScheduledAction(executeAt, action));
    }

    /** Main tick - call every client tick. */
    public void tick() {
        currentTick++;

        // Process scheduled actions
        Iterator<ScheduledAction> it = scheduledActions.iterator();
        while (it.hasNext()) {
            ScheduledAction sa = it.next();
            if (sa.executeAt <= currentTick) {
                queueAction(sa.action);
                it.remove();
            }
        }

        // Execute one action per tick (to maintain human-like pace)
        Runnable action = actionQueue.poll();
        if (action != null) {
            try {
                action.run();
            } catch (Exception e) {
                ClaudelinkLog.error("Action execution error: " + e);
            }
        }
    }

    public int getQueueSize() { return actionQueue.size() + scheduledActions.size(); }
    public long getCurrentTick() { return currentTick; }

    private static class ScheduledAction {
        final long executeAt;
        final Runnable action;
        ScheduledAction(long executeAt, Runnable action) {
            this.executeAt = executeAt;
            this.action = action;
        }
    }
}