package chen.shian.fong.controller;

import chen.shian.fong.service.FunctionAssistant;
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
@RequestMapping("/langchain4j/functionCall")
public class FunctionCallController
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

    @Resource(name = "lowLevelTool")
    private FunctionAssistant lowLevelFunctionAssistant;

    @Resource(name = "highLevelTool")
    private FunctionAssistant highLevelFunctionAssistant;

    //  http://localhost:2010/langchain4j/functionCall/test1
    @GetMapping(value = "/test1")
    public String test1()
    {
        String chat = lowLevelFunctionAssistant.chat("开一张发票,开票人叫ChenShianFong 税号随意模拟一个即可 金额：668.1");

        log.info("chat : {}", chat);

        return "success : "+ DateUtil.now() + "\t"+chat;
    }

    //  http://localhost:2010/langchain4j/functionCall/test2
    @GetMapping(value = "/test2")
    public String test2()
    {
        String chat = highLevelFunctionAssistant.chat("开一张发票,开票人叫ChenShianFong 税号随意模拟一个即可 金额：668.1");

        log.info("chat : {}", chat);

        return "success : "+ DateUtil.now() + "\t"+chat;
    }
}
