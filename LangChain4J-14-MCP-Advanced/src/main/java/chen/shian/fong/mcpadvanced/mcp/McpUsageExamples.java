package chen.shian.fong.mcpadvanced.mcp;

import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.ToolCallResult;
import dev.langchain4j.mcp.client.ToolDescriptor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class McpUsageExamples {

    private final McpClient sseClient;
    private final McpClient stdioClient;

    public McpUsageExamples(
            @Qualifier("mcpSseClient") McpClient sseClient,
            @Qualifier("mcpStdioClient") McpClient stdioClient) {
        this.sseClient = sseClient;
        this.stdioClient = stdioClient;
    }

    public List<ToolDescriptor> listToolsBySse() {
        return sseClient.listTools();
    }

    public ToolCallResult callToolBySse(String toolName, Map<String, Object> arguments) {
        return sseClient.callTool(toolName, arguments);
    }

    public List<ToolDescriptor> listToolsByStdio() {
        return stdioClient.listTools();
    }

    public ToolCallResult callToolByStdio(String toolName, Map<String, Object> arguments) {
        return stdioClient.callTool(toolName, arguments);
    }

    public ToolCallResult callFilesystemExample(String path) {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("path", path);
        return stdioClient.callTool("filesystem.read", arguments);
    }
}
