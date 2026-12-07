package com.claudelink.mcp.protocol;

import java.util.List;

public class ToolsListResult {
    private List<Tool> tools;

    public ToolsListResult(List<Tool> tools) {
        this.tools = tools;
    }

    public List<Tool> getTools() { return tools; }
}