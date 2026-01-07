package chen.shian.fong.mcpadvanced.mcp;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mcp")
public class McpClientSettings {

    private String sseBaseUrl;
    private Duration sseTimeout = Duration.ofSeconds(30);
    private String stdioCommand;
    private List<String> stdioArgs = new ArrayList<>();

    public String getSseBaseUrl() {
        return sseBaseUrl;
    }

    public void setSseBaseUrl(String sseBaseUrl) {
        this.sseBaseUrl = sseBaseUrl;
    }

    public Duration getSseTimeout() {
        return sseTimeout;
    }

    public void setSseTimeout(Duration sseTimeout) {
        this.sseTimeout = sseTimeout;
    }

    public String getStdioCommand() {
        return stdioCommand;
    }

    public void setStdioCommand(String stdioCommand) {
        this.stdioCommand = stdioCommand;
    }

    public List<String> getStdioArgs() {
        return stdioArgs;
    }

    public void setStdioArgs(List<String> stdioArgs) {
        this.stdioArgs = stdioArgs;
    }
}
