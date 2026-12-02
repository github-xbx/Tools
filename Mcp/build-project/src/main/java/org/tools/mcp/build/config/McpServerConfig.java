package org.tools.mcp.build.config;


import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.HttpServletStreamableServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.servlet.Servlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.tools.mcp.build.tool.ToolsSpecificationFactory;

import java.util.List;

@Configuration
public class McpServerConfig {

    @Bean
    public HttpServletStreamableServerTransportProvider mcpTransportProvider(){
        //构建传输层 ，指定消息端点（客户端发送请求的路径）
        return HttpServletStreamableServerTransportProvider.builder()
                .mcpEndpoint("/mcp/build") // Streamable HTTP 通常使用单一端点
                .build();
    }

    @Bean
    public ServletRegistrationBean<? extends Servlet> mcpServletRegistration(
            HttpServletStreamableServerTransportProvider transport) {
        // 第一个参数是 Servlet 实例，第二个是 URL 映射
        var registration = new ServletRegistrationBean<>(transport, "/mcp", "/mcp/*");
        registration.setAsyncSupported(true); // Streamable HTTP 必需
        return registration;
    }


    /**
     * 在你的配置类中，创建一个 @Bean 方法来构建 McpSyncServer。
     * 关键是调用 .tools(...) 方法，将定义的工具规范注册进去。
     *
     */
    @Bean
    public McpSyncServer mcpSyncServer(HttpServletStreamableServerTransportProvider transport, ToolsSpecificationFactory factory) {

        List<McpServerFeatures.SyncToolSpecification> list = factory.toolSpecificationList();
        McpSyncServer server = McpServer.sync(transport)
                .serverInfo("build-mcp-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(true) // 显式声明支持工具能力
                        .build()
                )
                .tools(list) // 注册你的构建工具
                .build();


        return server;
    }


}
