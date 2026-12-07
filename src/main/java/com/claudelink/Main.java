package com.claudelink;

import com.claudelink.mcp.McpServer;
import net.minecraft.client.main.Main as MinecraftMain;

/**
 * Standalone entry point for running the MCP server outside of Fabric.
 * This allows the mod JAR to be executed directly by Claude Code.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("Claudelink MCP Server");
        System.out.println("=====================");
        System.out.println("This mod must be run inside a Fabric Minecraft client.");
        System.out.println("Use ./gradlew runClient to launch with the mod loaded.");
        System.out.println("");
        System.out.println("Or add to your .mcp.json:");
        System.out.println("{");
        System.out.println("  \"mcpServers\": {");
        System.out.println("    \"claudelink\": {");
        System.out.println("      \"command\": \"java\",");
        System.out.println("      \"args\": [\"-jar\", \"claudelink-1.0.0.jar\"]");
        System.out.println("    }");
        System.out.println("  }");
        System.out.println("}");
        System.out.println("");
        System.out.println("The mod speaks MCP over stdio when loaded in Minecraft.");
    }
}