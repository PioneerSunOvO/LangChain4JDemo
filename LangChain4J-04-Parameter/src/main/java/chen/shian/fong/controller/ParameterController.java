package chen.shian.fong.controller;

import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@RestController
@RequestMapping("/langchain4j/parameter")
public class ParameterController
{
    @Resource(name = "deepseek")
    private OpenAiChatModel deepseek;

    @Resource(name = "xiaomi")
    private OpenAiChatModel xiaomi;

    @GetMapping("/")
    public String index()
    {
        return "Hello World!";
    }

    @GetMapping("/deepseek")
    public String deepseek(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        return deepseek.chat(question);
    }

    @GetMapping("/xiaomi")
    public String xiaomi(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        return xiaomi.chat(question);
    }

}
