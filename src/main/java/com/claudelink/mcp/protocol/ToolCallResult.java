package com.claudelink.mcp.protocol;

public class ToolCallResult {
    private Object content;
    private boolean isError;

    public ToolCallResult(Object content) {
        this.content = content;
        this.isError = false;
    }

    public ToolCallResult(Object content, boolean isError) {
        this.content = content;
        this.isError = isError;
    }

    public Object getContent() { return content; }
    public boolean isError() { return isError; }
}