package org.tools.mcp.build.tool.specification;

import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema;

public interface ToolSpecification {

    String getClassName();

    McpSchema.CallToolResult specification(McpSyncServerExchange exchange, McpSchema.CallToolRequest req);
}
