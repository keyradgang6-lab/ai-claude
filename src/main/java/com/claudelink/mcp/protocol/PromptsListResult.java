package com.claudelink.mcp.protocol;

import java.util.List;

public class PromptsListResult {
    private List<Object> prompts;

    public PromptsListResult(List<Object> prompts) {
        this.prompts = prompts;
    }

    public List<Object> getPrompts() { return prompts; }
}