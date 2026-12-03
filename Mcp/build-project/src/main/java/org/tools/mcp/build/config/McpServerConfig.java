package org.tools.mcp.build.config;


import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpAsyncServer;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.transport.HttpServletStreamableServerTransportProvider;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.servlet.Servlet;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.tools.mcp.build.tool.ToolsSpecificationFactory;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Configuration
public class McpServerConfig {


    // ==================== HTTP (Streamable HTTP) 传输 ====================

    /**
     * HTTP (Streamable HTTP) 传输层。
     * 供远程 / 网页客户端通过 HTTP 连接。
     */
    @Bean
    @ConditionalOnProperty(name = "mcp.http.enabled", havingValue = "true", matchIfMissing = true)
    public HttpServletStreamableServerTransportProvider httpTransportProvider() {
        return HttpServletStreamableServerTransportProvider.builder()
                .mcpEndpoint("/mcp/build") // Streamable HTTP 单一端点
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "mcp.http.enabled", havingValue = "true", matchIfMissing = true)
    public ServletRegistrationBean<? extends Servlet> mcpServletRegistration(
            HttpServletStreamableServerTransportProvider transport) {
        // 第一个参数是 Servlet 实例，第二个是 URL 映射
        var registration = new ServletRegistrationBean<>(transport, "/mcp", "/mcp/*");
        registration.setAsyncSupported(true); // Streamable HTTP 必需
        return registration;
    }

    /**
     * HTTP 通道对应的 MCP Server。
     */
    @Bean
    @ConditionalOnProperty(name = "mcp.http.enabled", havingValue = "true", matchIfMissing = true)
    public McpAsyncServer httpMcpServer(HttpServletStreamableServerTransportProvider httpTransport, ToolsSpecificationFactory factory) {
        List<McpServerFeatures.AsyncToolSpecification> asyncList = toAsyncList(factory);
        return McpServer.async(httpTransport)
                .serverInfo("http-build-mcp-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
                .tools(asyncList)
                .build();
    }

    // ==================== stdio 传输 ====================

    /**
     * Stdio 传输层。
     * 供本地客户端（Claude Desktop / Cursor / IDE 等）通过标准输入输出管道连接。
     */
    @Bean
    @ConditionalOnProperty(name = "mcp.stdio.enabled", havingValue = "true")
    public StdioServerTransportProvider stdioTransportProvider() {
        JacksonMcpJsonMapper jsonMapper = new JacksonMcpJsonMapper(new JsonMapper());
        // 默认使用 System.in / System.out
        return new StdioServerTransportProvider(jsonMapper);
    }

    /**
     * Stdio 通道对应的 MCP Server。
     * 与 HTTP 通道共享同一份工具注册，二者行为完全一致。
     */
    @Bean
    @ConditionalOnProperty(name = "mcp.stdio.enabled", havingValue = "true")
    public McpAsyncServer stdioMcpServer(StdioServerTransportProvider stdioTransport, ToolsSpecificationFactory factory) {
        List<McpServerFeatures.AsyncToolSpecification> asyncList = toAsyncList(factory);
        return McpServer.async(stdioTransport)
                .serverInfo("stdio-build-mcp-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder().tools(true).build())
                .tools(asyncList)
                .build();
    }

    // ==================== 构建逻辑 ====================

    /**
     * 将同步工具规范转换为异步工具规范（两个传输共享同一份列表）。
     */
    private List<McpServerFeatures.AsyncToolSpecification> toAsyncList(ToolsSpecificationFactory factory) {
        List<McpServerFeatures.SyncToolSpecification> syncList = factory.toolSpecificationList();
        return syncList.stream()
                .map(this::toAsync)
                .toList();
    }

    /**
     * 同步工具规范 -> 异步工具规范。
     * 保留原同步执行逻辑，仅将结果包装为 Mono 以适配异步 server。
     * 注意：同步 handler 未使用 exchange，故此处传 null。
     */
    private McpServerFeatures.AsyncToolSpecification toAsync(McpServerFeatures.SyncToolSpecification sync) {
        return new McpServerFeatures.AsyncToolSpecification(
                sync.tool(),
                (exchange, req) -> Mono.fromCallable(() -> sync.callHandler().apply(null, req))
        );
    }

}
