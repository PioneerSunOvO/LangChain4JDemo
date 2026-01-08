package chen.shian.fong;

import chen.shian.fong.config.McpClientProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * MCP 高阶用法 + RAG 实战模块启动类。
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@SpringBootApplication
@EnableConfigurationProperties(McpClientProperties.class)
public class McpAdvancedApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(McpAdvancedApplication.class, args);
    }
}
