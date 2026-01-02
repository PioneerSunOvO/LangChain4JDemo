package chen.shian.fong.controller;

import chen.shian.fong.service.ChatAssistant;
import chen.shian.fong.service.ChatMemoryAssistant;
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
@RequestMapping("/langchain4j/stream")
public class MemoryController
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

    @Resource(name = "windowChatMemoryStreamAiService")
    private ChatMemoryAssistant windowChatMemoryStreamAiService;

    @Resource(name = "tokenChatMemoryStreamAiService")
    private ChatMemoryAssistant tokenChatMemoryStreamAiService;

    /**
     * @Description: v1, 没有记忆缓存功能
     */
    @GetMapping(value = "/chatmemory/test1")
    public String chat()
    {

        String answer01 = chatAssistant.chat("你好，我的名字叫张三"); System.out.println("answer01返回结果：" + answer01);

        String answer02 = chatAssistant.chat("我的名字是什么"); System.out.println("answer02返回结果：" + answer02);

        return "success : " + DateUtil.now() + "<br> \n\n answer01: " + answer01 + "<br> \n\n answer02: " + answer02;
    }

    /**
     * @Description: MessageWindowChatMemory实现聊天功能
     */
    @GetMapping(value = "/chatmemory/test2")
    public String chatMessageWindowChatMemory()
    {
        String answer01 = windowChatMemoryStreamAiService.chat(1L, "你好！我的名字是Java.");
        log.info("answer01返回结果：" + answer01);
        String answer02 = windowChatMemoryStreamAiService.chat(1L, "我的名字是什么");
        log.info("answer02返回结果：" + answer02);

        String answer03 = windowChatMemoryStreamAiService.chat(3L, "你好！我的名字是C++");
        log.info("answer03返回结果：" + answer03);
        String answer04 = windowChatMemoryStreamAiService.chat(3L, "我的名字是什么");
        log.info("answer04返回结果：" + answer04);

        return "chatMessageWindowChatMemory success : " + DateUtil.now() + "<br> \n\n answer01: " + answer01 + "<br> "
                + "\n\n answer02: " + answer02 + "<br> \n\n answer03: " + answer03 + "<br> \n\n answer04: " + answer04;

    }

    /**
     * @Description: TokenWindowChatMemory实现聊天功能
     */
    @GetMapping(value = "/chatmemory/test3")
    public String chatTokenWindowChatMemory()
    {
        String answer01 = tokenChatMemoryStreamAiService.chat(1L, "你好！我的名字是mysql");
        log.info("result01: {}", answer01); String answer02 = tokenChatMemoryStreamAiService.chat(1L, "我的名字是什么");
        log.info("result02: {}", answer02);

        tokenChatMemoryStreamAiService.chat(2L, "你好！我的名字是oracle");
        String answer03 = tokenChatMemoryStreamAiService.chat(2L, "我的名字是什么"); log.info("result03: {}", answer03);

        return "chatTokenWindowChatMemory success : " + DateUtil.now() + "<br> \n\n answer01: " + answer01 + "<br> " +
                "\n\n answer02: " + answer02 + "<br> \n\n" + " answer03: " + answer03;
    }
}
