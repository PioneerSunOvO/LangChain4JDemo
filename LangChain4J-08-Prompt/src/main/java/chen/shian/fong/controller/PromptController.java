package chen.shian.fong.controller;

import chen.shian.fong.service.HistoryAssistant;
import chen.shian.fong.service.HistoryPrompt;
import chen.shian.fong.service.LawAssistant;
import cn.hutool.core.date.DateUtil;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/prompt")
public class PromptController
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

    // http://localhost:2008/langchain4j/prompt/test1
    @GetMapping(value = "/test1")
    public String test1()
    {
        String chat = lawAssistant.chat("什么是知识产权？",2000);
        log.info("什么是知识产权? answer:{}",chat);

        String chat2 = lawAssistant.chat("什么是java？",2000);
        log.info("什么是java? answer:{}",chat2);

        String chat3 = lawAssistant.chat("介绍下西瓜和芒果",2000);
        log.info("介绍下西瓜和芒果 answer:{}",chat3);

        String chat4 = lawAssistant.chat("飞机发动机原理",2000);
        log.info("飞机发动机原理 answer:{}",chat4);

        return "success : "+ DateUtil.now()+"<br> \n\n chat: "+chat+"<br> \n\n chat2: "+chat2 +"<br> \n\n chat3: "+chat3+"<br> \n\n chat4: "+chat4;
    }

    @GetMapping(value = "/test2")
    public String test2()
    {
        HistoryPrompt prompt = new HistoryPrompt();

        prompt.setLegal("唐代");
        prompt.setQuestion("介绍一下贞观之治");

        String chat = historyAssistant.chat(prompt);

        log.info("唐代 介绍一下贞观之治 answer:{}",chat);

        return "success : "+ DateUtil.now()+"<br> \n\n chat: "+chat;
    }


    /**
     * @Description: 单个参数可以使用{{it}》”占位符或者”{{参数名}”，如果为其他字符，系统不能自动识别会报错。
     * @Auther: 1Seeing.
     */
    @GetMapping(value = "/test3")
    public String test3()
    {
        // 默认 PromptTemplate 构造使用 it 属性作为默认占位符
        String role = "外科医生";
        String question = "牙疼";

        /*String role = "财务会计";
        String question = "人民币大写";*/

        //1 构造PromptTemplate模板
        PromptTemplate template = PromptTemplate.from("你是一个{{type}}助手,{{question}}怎么办");
        //2 由PromptTemplate生成Prompt
        Prompt prompt = template.apply(Map.of("type", role, "question", question));
        //3 Prompt提示词变成UserMessage
        UserMessage userMessage = prompt.toUserMessage();
        //4 调用大模型
        ChatResponse chatResponse = xiaomi.chat(userMessage);

        //4.1 后台打印
        log.info(chatResponse.aiMessage().text());
        //4.2 前台返回
        return "success : "+ DateUtil.now()+"<br> \n\n chat: "+chatResponse.aiMessage().text();
    }
}
