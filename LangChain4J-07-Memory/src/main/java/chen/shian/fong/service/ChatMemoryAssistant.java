package chen.shian.fong.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-02
 */
public interface ChatMemoryAssistant
{

    String chat(@MemoryId Long memoryId, @UserMessage String message);

    Flux<String> chatFlux(@MemoryId Long memoryId, @UserMessage String message);

}
