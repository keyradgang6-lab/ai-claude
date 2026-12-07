package com.claudelink.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JsonRpcRequest {
    @JsonProperty("jsonrpc")
    private String jsonrpc;

    @JsonProperty("method")
    private String method;

    @JsonProperty("params")
    private Object params;

    @JsonProperty("id")
    private String id;

    public String getMethod() { return method; }
    public Object getParams() { return params; }
    public String getId() { return id; }
}