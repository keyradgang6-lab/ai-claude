package com.claudelink.mcp.protocol;

public class ResourcesCapability {
    private boolean subscribe;
    private boolean listChanged;

    public ResourcesCapability(boolean subscribe, boolean listChanged) {
        this.subscribe = subscribe;
        this.listChanged = listChanged;
    }

    public boolean isSubscribe() { return subscribe; }
    public boolean isListChanged() { return listChanged; }
}