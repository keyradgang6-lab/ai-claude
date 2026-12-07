package com.claudelink.behavior;

import java.util.List;

/**
 * Sequence node - runs children in order until one fails or all succeed.
 */
public class SequenceNode extends BehaviorNode {
    private final List<BehaviorNode> children;
    private int currentChild = 0;

    public SequenceNode(MinecraftClient client, List<BehaviorNode> children) {
        super(client);
        this.children = children;
    }

    @Override
    public Status tick() {
        while (currentChild < children.size()) {
            BehaviorNode child = children.get(currentChild);
            Status status = child.tick();

            if (status == Status.RUNNING) {
                return Status.RUNNING;
            } else if (status == Status.FAILURE) {
                currentChild = 0; // Reset for next run
                return Status.FAILURE;
            } else { // SUCCESS
                currentChild++;
            }
        }
        currentChild = 0;
        return Status.SUCCESS;
    }

    @Override
    public void reset() {
        currentChild = 0;
        for (BehaviorNode child : children) {
            child.reset();
        }
    }
}