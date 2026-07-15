package org.sdau.aicodehelper.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.StreamableHttpMcpTransport;
import dev.langchain4j.service.tool.ToolProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;

/**
 * MCP 配置类
 *
 * 作用：
 * 1. 连接智谱 Web Search MCP Server
 * 2. 把 MCP Server 暴露出来的搜索工具注册成 LangChain4j ToolProvider
 * 3. 后续在 AiServices.builder(...).toolProvider(...) 中使用
 */
@Slf4j
@Configuration
@ConditionalOnProperty(
        prefix = "ai.mcp.zhipu-search",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class McpConfig {

    /**
     * 智谱 API Key
     *
     * application.yml:
     * ai.mcp.zhipu-search.api-key: ${ZHIPU_API_KEY}
     */
    @Value("${ai.mcp.zhipu-search.api-key}")
    private String zhipuApiKey;

    /**
     * 智谱官方 Web Search MCP 地址
     */
    @Value("${ai.mcp.zhipu-search.url:https://api.z.ai/api/mcp/web_search_prime/mcp}")
    private String zhipuSearchMcpUrl;

    /**
     * 是否打印 MCP 请求日志
     * 生产环境建议 false，避免日志泄露敏感信息
     */
    @Value("${ai.mcp.zhipu-search.log-requests:false}")
    private boolean logRequests;

    /**
     * 是否打印 MCP 响应日志
     */
    @Value("${ai.mcp.zhipu-search.log-responses:false}")
    private boolean logResponses;

    /**
     * 创建 MCP Transport
     *
     * 智谱 Web Search MCP 是远程 HTTP MCP 服务，
     * 所以这里使用 StreamableHttpMcpTransport。
     */
    @Bean(destroyMethod = "close")
    public McpTransport zhipuWebSearchMcpTransport() {
        return StreamableHttpMcpTransport.builder()
                .url(zhipuSearchMcpUrl)

                // 智谱 MCP 需要 Authorization 请求头
                .customHeaders(() -> Map.of(
                        "Authorization", "Bearer " + zhipuApiKey
                ))

                // HTTP 连接超时时间
                .timeout(Duration.ofSeconds(30))

                // 开发调试时可以打开，生产环境建议关闭
                .logRequests(logRequests)
                .logResponses(logResponses)

                .build();
    }

    /**
     * 创建 MCP Client
     */
    @Bean(destroyMethod = "close")
    public McpClient zhipuWebSearchMcpClient(McpTransport zhipuWebSearchMcpTransport) {
        return DefaultMcpClient.builder()
                // key 用于区分多个 MCP Client
                .key("zhipu-web-search")

                // 客户端名称，随便取，便于排查日志
                .clientName("springboot-rag")

                // 客户端版本
                .clientVersion("1.0.0")

                // 绑定 Transport
                .transport(zhipuWebSearchMcpTransport)

                // MCP 初始化超时
                .initializationTimeout(Duration.ofSeconds(30))

                // 工具调用超时，联网搜索可能稍慢，建议设置大一点
                .toolExecutionTimeout(Duration.ofSeconds(60))

                .build();
    }

    /**
     * 把智谱 MCP 工具暴露给 LangChain4j
     *
     * 后续在 AiServices.builder(...).toolProvider(zhipuWebSearchToolProvider) 中使用。
     */
    @Bean
    public ToolProvider zhipuWebSearchToolProvider(McpClient zhipuWebSearchMcpClient) {
        return McpToolProvider.builder()
                .mcpClients(zhipuWebSearchMcpClient)

                // 智谱官方 Web Search MCP 的工具名
                // 只暴露搜索工具，避免无关工具干扰模型选择
                .filterToolNames("web_search_prime")

                // 如果 MCP 服务不可用，启动/调用时直接暴露问题，便于排查
                .failIfOneServerFails(true)

                .build();
    }
}