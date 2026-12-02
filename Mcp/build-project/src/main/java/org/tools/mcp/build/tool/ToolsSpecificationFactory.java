package org.tools.mcp.build.tool;

import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;
import org.tools.mcp.build.tool.specification.ToolSpecification;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class ToolsSpecificationFactory {


    private final McpTools mcpTools;
    private final Map<String, ToolSpecification> map;

    public ToolsSpecificationFactory(McpTools mcpTools, List<ToolSpecification> list) {
        this.mcpTools = mcpTools;
        map = list.stream().collect(Collectors.toMap(ToolSpecification::getClassName, v -> v));
    }




    /**
     * 定义输出 Schema  ai靠这个理解参数
     */
    public List<SyncToolSpecification> toolSpecificationList(){

        List<SyncToolSpecification> list = new ArrayList<>();

        for (McpTools.ToolEntry toolConfig : mcpTools.tools()) {
            McpTools.InputSchema inputSchemaConfig = toolConfig.inputSchema();

            // 1. 定义输入 Schema：AI 靠这个理解参数
            Map<String, Object> inputSchema = Map.of(
                    "type", inputSchemaConfig.type(),
                    "properties", inputSchemaConfig.properties(),
                    "required", inputSchemaConfig.required()  //必填参数
            );

            //2. 创建 Tool 元数据
            McpSchema.Tool tool = McpSchema.Tool.builder(toolConfig.name(), inputSchema)
                    .description(toolConfig.description())
                    .build();
            McpSchema.Tool tool1 = McpSchema.Tool.builder("build_project", inputSchema)
                    .description("在指定目录执行 构建命令，并返回结果")
                    .build();
            System.out.println(tool1);
            System.out.println(tool);
            //3. 包装执行逻辑： 这个就是ai调用时真正执行的代码
            ToolSpecification toolSpecification = map.get(toolConfig.handler());
            if (toolSpecification != null){
                SyncToolSpecification syncToolSpecification = new SyncToolSpecification(tool, (toolSpecification::specification));
                list.add(syncToolSpecification);
            }

        }

        return list;
    }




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
                .description("在指定目录执行 构建命令，并返回结果")
                .build();


        //3. 包装执行逻辑： 这个就是ai调用时真正执行的代码
       // return new SyncToolSpecification(tool, BuildToolSpecification::tool);
        return null;
    }




}
