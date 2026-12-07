package com.claudelink.behavior;

import java.util.List;

/**
 * Selector node - runs children in order until one succeeds.
 */
public class SelectorNode extends BehaviorNode {
    private final List<BehaviorNode> children;
    private int currentChild = 0;

    public SelectorNode(MinecraftClient client, List<BehaviorNode> children) {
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
            } else if (status == Status.SUCCESS) {
                currentChild = 0;
                return Status.SUCCESS;
            } else { // FAILURE
                currentChild++;
            }
        }
        currentChild = 0;
        return Status.FAILURE;
    }

    @Override
    public void reset() {
        currentChild = 0;
        for (BehaviorNode child : children) {
            child.reset();
        }
    }
}