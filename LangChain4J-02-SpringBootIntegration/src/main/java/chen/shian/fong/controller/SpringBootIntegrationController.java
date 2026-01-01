package chen.shian.fong.controller;

import chen.shian.fong.service.Assistant;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("/langchain4j/integration")
public class SpringBootIntegrationController
{
    @Resource
    private ChatModel chatModel;

    @RequestMapping("/chat")
    public String chat1(@RequestParam(value = "prompt", defaultValue = "你是谁？") String prompt)
    {
        return chatModel.chat(prompt);
    }


    @Autowired
    private Assistant assistant;

    @GetMapping("/chat2")
    public String chat2(@RequestParam(value = "prompt", defaultValue = "你是谁？") String prompt)
    {
        return assistant.chat(prompt);
    }
}
