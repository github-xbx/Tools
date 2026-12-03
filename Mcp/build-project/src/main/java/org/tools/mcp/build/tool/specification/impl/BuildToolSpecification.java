package org.tools.mcp.build.tool.specification.impl;

import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.*;
import org.springframework.stereotype.Service;
import org.tools.mcp.build.tool.specification.AbstractToolSpecification;
import org.tools.mcp.build.utils.ProjectBuildUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * mcp tool 功能实现
 */
@Service
public class BuildToolSpecification extends AbstractToolSpecification {



    public CallToolResult specification(McpSyncServerExchange exchange, CallToolRequest req){
        Map<String, Object> arguments = req.arguments();
        String projectPath = (String) arguments.get("projectPath");
        String command = (String) arguments.get("command");

        List<Content> contents = new ArrayList<>();
        boolean isError;
        // 实际执行构建命令的逻辑（与 Spring AI 版本内部相同）
        try {
            String result = executeBuild(projectPath, command);
            contents.add(McpSchema.TextContent.builder(result).build());
            isError = false;
        } catch (Exception e) {
            contents.add(McpSchema.TextContent.builder(e.getMessage()).build());
            isError = true;
        }

        // 4. 将结果包装成 MCP 标准响应返回给 AI
        return McpSchema.CallToolResult.builder()
                .content(contents)
                .isError(isError) // 根据执行结果设置
                .build();
    }


    private static String executeBuild(String projectPath, String command) throws Exception {
        ProjectBuildUtil buildUtil = new ProjectBuildUtil();
        return buildUtil.build(new File(projectPath), command);
    }

}
