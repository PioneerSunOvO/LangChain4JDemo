package chen.shian.fong.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP Client 配置，集中管理 STDIO 与 SSE 方式所需参数。
 *
 * <p>可在 application.yml 中配置 command、SSE 地址等信息。</p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Data
@ConfigurationProperties(prefix = "mcp")
public class McpClientProperties
{
    private Stdio stdio = new Stdio();

    private Sse sse = new Sse();

    @Data
    public static class Stdio
    {
        /**
         * MCP Server 命令行启动方式，如：npx -y @xxx/mcp-server。
         */
        private List<String> command = new ArrayList<>();

        /**
         * 可选：API Key 的环境变量名称。
         */
        private String apiKeyEnv;

        /**
         * 可选：API Key 的环境变量 key（例如 BAIDU_MAP_API_KEY）。
         */
        private String apiKeyName;
    }

    @Data
    public static class Sse
    {
        /**
         * MCP SSE 基础地址，如：http://localhost:3000
         */
        private String baseUrl;

        /**
         * SSE 流端点，如：/sse
         */
        private String ssePath;

        /**
         * 消息 POST 端点，如：/message
         */
        private String messagePath;
    }
}
