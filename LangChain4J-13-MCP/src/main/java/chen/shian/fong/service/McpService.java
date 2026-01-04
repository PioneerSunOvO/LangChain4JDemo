package chen.shian.fong.service;

import reactor.core.publisher.Flux;

/**
 * @description:
 * @author: 1Seeing.
 * @since: 2026-01-03 18:18
 */
public interface McpService
{
    Flux<String> chat(String question);
}
