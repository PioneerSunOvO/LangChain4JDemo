package chen.shian.fong.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 *
 * @author : 1Seeing.
 * @since : 2026-01-02 23:56
 */
public interface LawAssistant
{
    @SystemMessage("你是一位专业的中国法律顾问，只回答与中国法律相关的问题。" +
            "输出限制：对于其他领域的问题禁止回答，直接返回'抱歉，我只能回答中国法律相关的问题。'")
    @UserMessage("请回答以下法律问题：{{prompt}},字数控制在{{length}}以内")
    String chat(@V("prompt") String question, @V("length") int length);
}
