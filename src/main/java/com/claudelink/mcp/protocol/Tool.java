package com.claudelink.mcp.protocol;

public class Tool {
    private String name;
    private String description;
    private Object inputSchema;

    public Tool(String name, String description) {
        this.name = name;
        this.description = description;
        this.inputSchema = new Object();
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Object getInputSchema() { return inputSchema; }
}