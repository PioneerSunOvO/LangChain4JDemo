package chen.shian.fong.controller;

import chen.shian.fong.service.McpService;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolProvider;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 第1步，如何进行mcp编码
 * https://docs.langchain4j.dev/tutorials/mcp#creating-an-mcp-tool-provider
 *
 * 第2步，如何使用baidu map mcp，它提供了哪些功能对外服务
 * https://mcp.so/zh/server/baidu-map/baidu-maps?tab=tools
 *
 * http://localhost:2013/mcp/chat?question=查询61.149.121.66归属地
 * http://localhost:2013/mcp/chat?question=查询北京天气
 * http://localhost:2013/mcp/chat?question=查询昌平到天安门路线规划
 * 
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/mcp")
public class MCPController {

        @Resource(name = "xiaomiStreaming")
        private StreamingChatModel streamingChatModel;

        /**
         * @description: 百度地图MCP接口 http://localhost:2013/langchain4j/mcp/baidu-map/chat
         * @author: 1Seeing.
         * @since: 2026-01-03 19:42
         * @param: [java.lang.String]
         * @return: reactor.core.publisher.Flux<java.lang.String>
         */
        @GetMapping("/baidu-map/chat")
        public Flux<String> baiduMapChat(@RequestParam("question") String question) {
                /**
                 * 1.构建McpTransport协议
                 *
                 * 1.1 cmd：启动 Windows 命令行解释器。
                 * 1.2 /c：告诉 cmd 执行完后面的命令后关闭自身。
                 * 1.3 npx：npx = npm execute package，Node.js 的一个工具，用于执行 npm 包中的可执行文件。
                 * 1.4 -y 或 --yes：自动确认操作（类似于默认接受所有提示）。
                 * 1.5 @baidumap/mcp-server-baidu-map：要通过 npx 执行的 npm 包名
                 * 1.6 BAIDU_MAP_API_KEY 是访问百度地图开放平台API的AK
                 */
                McpTransport transport = new StdioMcpTransport.Builder()
                                .command(List.of("cmd", "/c", "npx", "-y", "@baidumap/mcp-server-baidu-map"))
                                .environment(Map.of("BAIDU_MAP_API_KEY", System.getenv("ai_baidu_map")))
                                .build();

                // 2.构建McpClient客户端
                McpClient mcpClient = new DefaultMcpClient.Builder()
                                .transport(transport)
                                .build();

                // 3.创建工具集和原生的FunctionCalling类似
                ToolProvider toolProvider = McpToolProvider.builder()
                                .mcpClients(List.of(mcpClient))
                                .build();

                // 4.通过AiServivces给我们自定义接口McpService构建实现类并将工具集和大模型赋值给AiService
                McpService mcpService = AiServices.builder(McpService.class)
                                .streamingChatModel(streamingChatModel)
                                .toolProvider(toolProvider)
                                .build();

                // 5.调用我们定义的HighApi接口,通过大模型对百度mcpserver调用
                return mcpService.chat(question);
        }

        /**
         * @description: 高德地图MCP接口 http://localhost:2013/langchain4j/mcp/gaode-map/chat
         * @author: 1Seeing.
         * @since: 2026-01-03 19:42
         * @param: [java.lang.String]
         * @return: reactor.core.publisher.Flux<java.lang.String>
         */
        @GetMapping("/gaode-map/chat")
        public Flux<String> gaodeMapChat(@RequestParam("question") String question) {
                /**
                 * 1.构建McpTransport协议
                 * 1.1 cmd：启动 Windows 命令行解释器。
                 * 1.2 /c：告诉 cmd 执行完后面的命令后关闭自身。
                 * 1.3 npx：npx = npm execute package，Node.js 的一个工具，用于执行 npm 包中的可执行文件。
                 * 1.4 -y 或 --yes：自动确认操作（类似于默认接受所有提示）。
                 * 1.5 @amap/mcp-server-gaode-map：要通过 npx 执行的 npm 包名
                 * 1.6 AMAP_API_KEY 是访问高德地图开放平台API的AK
                 */
                McpTransport transport = new StdioMcpTransport.Builder()
                                .command(List.of("cmd", "/c", "npx", "-y", "@amap/mcp-server-gaode-map"))
                                .environment(Map.of("AMAP_API_KEY", System.getenv("ai_gaode_map")))
                                .build();
                // 2.构建McpClient客户端
                McpClient mcpClient = new DefaultMcpClient.Builder()
                                .transport(transport)
                                .build();

                // 3.创建工具集和原生的FunctionCalling类似
                ToolProvider toolProvider = McpToolProvider.builder()
                                .mcpClients(List.of(mcpClient))
                                .build();

                // 4.通过AiServivces给我们自定义接口McpService构建实现类并将工具集和大模型赋值给AiService
                McpService mcpService = AiServices.builder(McpService.class)
                                .streamingChatModel(streamingChatModel)
                                .toolProvider(toolProvider)
                                .build();

                // 5.调用我们定义的HighApi接口,通过大模型对高德mcpserver调用
                return mcpService.chat(question);
        }
}
