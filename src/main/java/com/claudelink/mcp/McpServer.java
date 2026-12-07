package com.claudelink.mcp;

import com.claudelink.ClaudelinkLog;
import com.claudelink.mcp.protocol.*;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MCP server running on stdio. Claude Code connects by launching this
 * process (or the Fabric mod that hosts it) and communicating via JSON-RPC 2.0.
 *
 * Protocol: MCP over stdio
 * - Reads JSON-RPC requests from stdin
 * - Writes JSON-RPC responses to stdout
 */
public class McpServer {
    private final ObjectMapper mapper;
    private final MinecraftClient client;
    private final ToolRegistry toolRegistry;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private BufferedReader reader;
    private PrintWriter writer;

    public McpServer(MinecraftClient client) {
        this.client = client;
        this.mapper = new ObjectMapper();
        this.toolRegistry = new ToolRegistry(client);
    }

    public void run() {
        running.set(true);
        reader = new BufferedReader(new InputStreamReader(System.in));
        writer = new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)), true);

        ClaudelinkLog.info("MCP server starting on stdio");
        sendInitializeResponse();

        String line;
        try {
            while (running.get() && (line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                ClaudelinkLog.debug("RX: " + line);
                processMessage(line);
            }
        } catch (IOException e) {
            ClaudelinkLog.error("MCP server IO error: " + e.getMessage());
        } finally {
            running.set(false);
            ClaudelinkLog.info("MCP server stopped");
        }
    }

    private void sendInitializeResponse() {
        // Send initial handshake
        var response = new JsonRpcResponse(
                "2.0",
                new InitializeResult(
                        "claudelink-1.0.0",
                        new ServerCapabilities(
                                new ToolsCapability(true, false),
                                new ResourcesCapability(false, false),
                                new PromptsCapability(false)
                        )
                ),
                null
        );
        sendResponse(response);
    }

    private void processMessage(String json) {
        try {
            JsonRpcRequest request = mapper.readValue(json, JsonRpcRequest.class);
            ClaudelinkLog.debug("Processing method: " + request.method());

            Object result = switch (request.method()) {
                case "initialize" -> handleInitialize(request);
                case "tools/list" -> handleToolsList(request);
                case "tools/call" -> handleToolsCall(request);
                default -> throw new McpException(-32601, "Method not found: " + request.method());
            };

            sendResponse(new JsonRpcResponse("2.0", result, null));

        } catch (JsonProcessingException e) {
            ClaudelinkLog.error("JSON parse error: " + e.getMessage());
            sendError(-32700, "Parse error");
        } catch (McpException e) {
            ClaudelinkLog.error("MCP error: " + e.getMessage());
            sendError(e.code, e.getMessage());
        } catch (Exception e) {
            ClaudelinkLog.error("Unexpected error: " + e);
            sendError(-32603, "Internal error: " + e.getMessage());
        }
    }

    private Object handleInitialize(JsonRpcRequest req) {
        return new InitializeResult(
                "claudelink-1.0.0",
                new ServerCapabilities(
                        new ToolsCapability(true, false),
                        new ResourcesCapability(false, false),
                        new PromptsCapability(false)
                )
        );
    }

    private Object handleToolsList(JsonRpcRequest req) {
        return new ToolsListResult(toolRegistry.listTools());
    }

    private Object handleToolsCall(JsonRpcRequest req) {
        try {
            var params = mapper.convertValue(req.params(), ToolCallParams.class);
            var result = toolRegistry.callTool(params.name(), params.arguments());
            return new ToolCallResult(result);
        } catch (Exception e) {
            return new McpError("Error calling tool: " + e.getMessage(), -32603);
        }
    }

    private Object handleResourcesList(JsonRpcRequest req) {
        return new ResourcesListResult(Collections.emptyList());
    }

    private Object handlePromptsList(JsonRpcRequest req) {
        return new PromptsListResult(Collections.emptyList());
    }

    private void sendResponse(Object response) {
        try {
            String json = mapper.writeValueAsString(response);
            ClaudelinkLog.debug("TX: " + json);
            writer.println(json);
            writer.flush();
        } catch (Exception e) {
            ClaudelinkLog.error("Response serialize error: " + e.getMessage());
        }
    }

    private void sendError(int code, String message) {
        sendResponse(new JsonRpcResponse("2.0", null, new JsonRpcError(code, message)));
    }

    public void stop() {
        running.set(false);
    }

    public boolean isRunning() {
        return running.get();
    }
}