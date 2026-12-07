package com.claudelink.mcp.protocol;

public class JsonRpcResponse {
    private String jsonrpc;
    private Object result;
    private JsonRpcError error;

    public JsonRpcResponse(String jsonrpc, Object result, JsonRpcError error) {
        this.jsonrpc = jsonrpc;
        this.result = result;
        this.error = error;
    }

    public String getJsonrpc() { return jsonrpc; }
    public Object getResult() { return result; }
    public JsonRpcError getError() { return error; }
}