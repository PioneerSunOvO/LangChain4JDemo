package chen.shian.fong.mcpadvanced.mcp;

import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.transport.McpTransport;
import dev.langchain4j.mcp.transport.sse.SseMcpTransport;
import dev.langchain4j.mcp.transport.stdio.StdioMcpTransport;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(McpClientSettings.class)
public class McpClientConfiguration {

    @Bean("mcpSseClient")
    public McpClient mcpSseClient(McpClientSettings settings) {
        McpTransport transport = SseMcpTransport.builder()
                .baseUrl(settings.getSseBaseUrl())
                .connectTimeout(settings.getSseTimeout())
                .build();
        return McpClient.builder()
                .transport(transport)
                .build();
    }

    @Bean("mcpStdioClient")
    public McpClient mcpStdioClient(McpClientSettings settings) {
        List<String> args = settings.getStdioArgs();
        McpTransport transport = StdioMcpTransport.builder()
                .command(settings.getStdioCommand())
                .args(args)
                .build();
        return McpClient.builder()
                .transport(transport)
                .build();
    }
}
