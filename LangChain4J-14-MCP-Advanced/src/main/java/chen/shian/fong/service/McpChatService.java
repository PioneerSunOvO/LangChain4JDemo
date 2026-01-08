package chen.shian.fong.service;

import reactor.core.publisher.Flux;

/**
 * MCP 工具调用服务接口。
 *
 * <p>通过 AiServices 动态生成实现类，结合 MCP ToolProvider 调用 MCP Server。</p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
public interface McpChatService
{
    /**
     * 发送问题并返回流式答案。
     *
     * @param question 用户问题
     * @return 流式答案
     */
    Flux<String> chat(String question);
}
