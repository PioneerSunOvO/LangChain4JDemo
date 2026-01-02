package chen.shian.fong.controller;

import chen.shian.fong.service.ChatAssistant;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/stream")
public class StreamController
{
    @Resource(name = "deepseek")
    private OpenAiChatModel deepseek;

    @Resource(name = "xiaomi")
    private OpenAiChatModel xiaomi;

    @Resource(name = "qwen")
    private OpenAiChatModel qwen;

    @Resource(name = "deepseekStreaming")
    private StreamingChatModel deepseekStreaming;

    @Resource(name = "xiaomiStreaming")
    private StreamingChatModel xiaomiStreaming;

    @Resource(name = "qwenStreaming")
    private StreamingChatModel qwenStreaming;

    @Resource(name = "streamAiService")
    private ChatAssistant chatAssistant;


    @SneakyThrows
    @RequestMapping("/lowLevel")
    public Flux<String> lowLevel(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        return Flux.create(sink -> {
            xiaomiStreaming.chat(question, new StreamingChatResponseHandler() {
                @Override
                public void onPartialResponse(String partialResponse)
                {
                    sink.next(partialResponse);
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse)
                {
                    log.info("completeResponse: {}", completeResponse);
                    sink.complete();
                }

                @Override
                public void onError(Throwable error) {
                    log.error("error", error);
                    sink.error(error);
                }
            });
        });
    }
    @SneakyThrows
    @RequestMapping("/lowLevelDebug")
    public Flux<String> lowLevelDebug(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        return Flux.create(sink -> {
            xiaomiStreaming.chat(question, new StreamingChatResponseHandler() {
                @Override
                public void onPartialResponse(String partialResponse)
                {
                    log.info("partialResponse: {}", partialResponse);
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse)
                {
                    log.info("completeResponse: {}", completeResponse);
                }

                @Override
                public void onError(Throwable error) {
                    log.error("error", error);
                    sink.error(error);
                }
            });
        });
    }

    @GetMapping("/highLevel")
    public Flux<String> highLevel(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        return chatAssistant.chatFlux(question);
    }


}
