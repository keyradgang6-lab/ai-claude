package com.claudelink.mcp.protocol;

public class ServerCapabilities {
    private ToolsCapability tools;
    private ResourcesCapability resources;
    private PromptsCapability prompts;

    public ServerCapabilities(ToolsCapability tools, ResourcesCapability resources, PromptsCapability prompts) {
        this.tools = tools;
        this.resources = resources;
        this.prompts = prompts;
    }

    public ToolsCapability getTools() { return tools; }
    public ResourcesCapability getResources() { return resources; }
    public PromptsCapability getPrompts() { return prompts; }
}