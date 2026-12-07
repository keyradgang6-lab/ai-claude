package com.claudelink.mcp.protocol;

import java.util.List;

public class ResourcesListResult {
    private List<Object> resources;

    public ResourcesListResult(List<Object> resources) {
        this.resources = resources;
    }

    public List<Object> getResources() { return resources; }
}