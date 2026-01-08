package chen.shian.fong.controller;

import chen.shian.fong.config.McpClientProperties;
import chen.shian.fong.service.McpChatService;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.sse.SseMcpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 高阶调用示例。
 *
 * <p>包含 STDIO / SSE 两种 MCP Client 接入方式。</p>
 *
 * <p>
 * 示例：
 * <ul>
 *     <li>STDIO: http://localhost:2014/langchain4j/mcp-advanced/stdio/chat?question=查询北京天气</li>
 *     <li>SSE: http://localhost:2014/langchain4j/mcp-advanced/sse/chat?question=查询上海天气</li>
 * </ul>
 * </p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/mcp-advanced")
public class McpAdvancedController
{
    @Resource
    private StreamingChatModel streamingChatModel;

    @Resource
    private McpClientProperties mcpClientProperties;

    /**
     * STDIO 方式调用 MCP Server。
     *
     * <p>适用于本地 MCP Server 或通过 npx 启动的 MCP Server。</p>
     */
    @GetMapping(value = "/stdio/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stdioChat(@RequestParam("question") String question)
    {
        McpTransport transport = buildStdioTransport();
        return chatWithMcp(question, transport);
    }

    /**
     * SSE 方式调用 MCP Server。
     *
     * <p>适用于远程 MCP Server，HTTP 协议即可完成连接。</p>
     */
    @GetMapping(value = "/sse/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> sseChat(@RequestParam("question") String question)
    {
        McpTransport transport = buildSseTransport();
        return chatWithMcp(question, transport);
    }

    private Flux<String> chatWithMcp(String question, McpTransport transport)
    {
        // 1.构建 MCP Client
        McpClient mcpClient = new DefaultMcpClient.Builder()
                .transport(transport)
                .build();

        // 2.创建 MCP ToolProvider（将 MCP Server 的 Tools 注册到 LLM）
        ToolProvider toolProvider = McpToolProvider.builder()
                .mcpClients(List.of(mcpClient))
                .build();

        // 3.构建 AiService 并执行问题
        McpChatService mcpChatService = AiServices.builder(McpChatService.class)
                .streamingChatModel(streamingChatModel)
                .toolProvider(toolProvider)
                .build();

        return mcpChatService.chat(question);
    }

    private McpTransport buildStdioTransport()
    {
        List<String> command = mcpClientProperties.getStdio().getCommand();
        if (CollectionUtils.isEmpty(command))
        {
            throw new IllegalStateException("mcp.stdio.command 不能为空，请在 application.yml 中配置 MCP Server 命令。");
        }

        Map<String, String> environment = new HashMap<>();
        String apiKeyEnv = mcpClientProperties.getStdio().getApiKeyEnv();
        String apiKeyName = mcpClientProperties.getStdio().getApiKeyName();
        if (apiKeyEnv != null && apiKeyName != null)
        {
            String apiKey = System.getenv(apiKeyEnv);
            if (apiKey != null && !apiKey.isBlank())
            {
                environment.put(apiKeyName, apiKey);
            }
        }

        return new StdioMcpTransport.Builder()
                .command(command)
                .environment(environment)
                .build();
    }

    private McpTransport buildSseTransport()
    {
        McpClientProperties.Sse sse = mcpClientProperties.getSse();
        if (sse.getBaseUrl() == null || sse.getBaseUrl().isBlank())
        {
            throw new IllegalStateException("mcp.sse.base-url 不能为空，请在 application.yml 中配置 MCP SSE 地址。");
        }

        return new SseMcpTransport.Builder()
                .baseUrl(sse.getBaseUrl())
                .ssePath(sse.getSsePath())
                .messagePath(sse.getMessagePath())
                .build();
    }
}
