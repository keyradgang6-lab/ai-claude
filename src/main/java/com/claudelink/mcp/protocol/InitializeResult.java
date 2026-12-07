package com.claudelink.mcp.protocol;

public class InitializeResult {
    private String protocolVersion;
    private ServerCapabilities capabilities;

    public InitializeResult(String protocolVersion, ServerCapabilities capabilities) {
        this.protocolVersion = protocolVersion;
        this.capabilities = capabilities;
    }

    public String getProtocolVersion() { return protocolVersion; }
    public ServerCapabilities getCapabilities() { return capabilities; }
}