package org.tools.mcp.build.tool;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;


@ConfigurationProperties(prefix = "mcp")
public record McpTools(
        List<ToolEntry> tools
) {
    public record ToolEntry(
            String name,
            String description,
            InputSchema inputSchema,
            String handler
    ){ }

    public record InputSchema(
            String type,
            Map<String, Map<String,String>> properties,
            List<String> required
    ){}

}



