package org.tools.mcp.build.tool;

import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;

import java.util.List;
import java.util.Map;

public class BuildTool {

    /**
     * 定义输出 Schema  ai靠这个理解参数
     */
    public static SyncToolSpecification buildProjectTool(){

        // 1. 定义输入 Schema：AI 靠这个理解参数
        Map<String, Object> inputSchema = Map.of(
                "type","object",
                "properties",Map.of(
                        "projectPath", Map.of("type", "string", "description", "项目根目录的绝对路径"),
                        "command", Map.of("type", "string", "description","构建命令，例如 clean package。为空则自动检测")
                ),
                "required",List.of("projectPath")  //必填参数

        );

        //2. 创建 Tool 元数据
        McpSchema.Tool tool = McpSchema.Tool.builder("build_project", inputSchema)
                .description("在指定目录执行 Maven 或 Gradle 构建，并返回结果")
                .build();


        //3. 包装执行逻辑： 这个就是ai调用时真正执行的代码
        return new SyncToolSpecification(tool, (exchange, req) -> {

            Map<String, Object> arguments = req.arguments();
            //Map<String, Object> properties = ( Map<String, Object>) arguments.get("properties");
            String projectPath = (String) arguments.get("projectPath");
            String command = (String) arguments.get("command");

            // 实际执行构建命令的逻辑（与 Spring AI 版本内部相同）
            String result = executeBuild(projectPath, command);

            // 4. 将结果包装成 MCP 标准响应返回给 AI
            return McpSchema.CallToolResult.builder()
                    .content(List.of(McpSchema.TextContent.builder(result).build()))
                    .isError(false) // 根据执行结果设置
                    .build();
        });

    }


}
