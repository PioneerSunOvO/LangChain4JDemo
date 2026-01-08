package chen.shian.fong.controller;

import chen.shian.fong.rag.RagService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * RAG 实战高阶用法示例。
 *
 * <p>
 * 示例：
 * <ul>
 *     <li>Easy RAG: http://localhost:2014/langchain4j/mcp-advanced/rag/easy?question=什么是RAG</li>
 *     <li>Naive RAG: http://localhost:2014/langchain4j/mcp-advanced/rag/naive?question=STDIO适合什么场景</li>
 *     <li>Advanced RAG: http://localhost:2014/langchain4j/mcp-advanced/rag/advanced?question=Easy RAG有什么价值</li>
 * </ul>
 * </p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/mcp-advanced/rag")
public class RagAdvancedController
{
    @Resource
    private RagService ragService;

    @GetMapping("/easy")
    public String easy(@RequestParam("question") String question)
    {
        return ragService.easyRag(question);
    }

    @GetMapping("/naive")
    public String naive(@RequestParam("question") String question)
    {
        return ragService.naiveRag(question);
    }

    @GetMapping("/advanced")
    public String advanced(@RequestParam("question") String question)
    {
        return ragService.advancedRag(question);
    }
}
