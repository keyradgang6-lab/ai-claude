package com.claudelink.mcp.protocol;

public class ToolsCapability {
    private boolean listChanged;

    public ToolsCapability(boolean listChanged) {
        this.listChanged = listChanged;
    }

    public boolean isListChanged() { return listChanged; }
}