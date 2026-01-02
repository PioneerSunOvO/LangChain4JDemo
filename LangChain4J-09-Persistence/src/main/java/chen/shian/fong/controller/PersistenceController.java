package chen.shian.fong.controller;

import chen.shian.fong.service.ChatPersistenceAssistant;
import chen.shian.fong.service.HistoryAssistant;
import chen.shian.fong.service.LawAssistant;
import cn.hutool.core.date.DateUtil;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/persistence")
public class PersistenceController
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

    @Resource
    private LawAssistant lawAssistant;

    @Resource
    private HistoryAssistant historyAssistant;

    @Resource
    private ChatPersistenceAssistant chatPersistenceAssistant;

        // http://localhost:2009/langchain4j/persistence/test1
    @GetMapping("/test1")
    public String test1()
    {
        chatPersistenceAssistant.chat(1L, "你好！我的名字是redis");
        chatPersistenceAssistant.chat(2L, "你好！我的名字是nacos");

        String chat = chatPersistenceAssistant.chat(1L, "我的名字是什么");
        log.info("chat1 answer: {}", chat);

        chat = chatPersistenceAssistant.chat(2L, "我的名字是什么");
        log.info("chat2 answer: {}", chat);

        return "testChatPersistence success : "+ DateUtil.now();
    }

    // http://localhost:2009/langchain4j/persistence/test2
    @GetMapping("/test2")
    public String test2()
    {
        String chat = chatPersistenceAssistant.chat(1L, "我的名字是什么");
        log.info("chat1 answer: {}", chat);
        chat = chatPersistenceAssistant.chat(2L, "我的名字是什么");
        log.info("chat2 answer: {}", chat);
        return "testChatPersistence success : "+ DateUtil.now();
    }

}
