package com.claudelink.mcp.protocol;

public class PromptsCapability {
    private boolean listChanged;

    public PromptsCapability(boolean listChanged) {
        this.listChanged = listChanged;
    }

    public boolean isListChanged() { return listChanged; }
}