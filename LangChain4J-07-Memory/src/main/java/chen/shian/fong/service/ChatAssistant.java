package chen.shian.fong.service;

import reactor.core.publisher.Flux;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-02
 */
public interface ChatAssistant
{

    String chat(String message);

    Flux<String> chatFlux(String message);

}
