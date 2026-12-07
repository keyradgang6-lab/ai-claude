package com.claudelink.mcp;

import java.util.Map;

public interface Tool {
    String getName();
    String getDescription();
    String getInputSchema(); // JSON schema as string
    Object execute(Map<String, Object> args);
}