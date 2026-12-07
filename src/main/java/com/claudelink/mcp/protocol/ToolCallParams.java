package com.claudelink.mcp.protocol;

public class ToolCallParams {
    private String name;
    private Object arguments;

    public ToolCallParams() {}

    public ToolCallParams(String name, Object arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    public String getName() { return name; }
    public Object getArguments() { return arguments; }
}