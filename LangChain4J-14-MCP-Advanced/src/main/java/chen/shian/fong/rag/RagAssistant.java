package chen.shian.fong.rag;

/**
 * Easy RAG 使用的 AiService 接口。
 *
 * <p>由 LangChain4j 在运行时生成实现。</p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
public interface RagAssistant
{
    /**
     * 向 RAG 机器人提问。
     *
     * @param question 用户问题
     * @return 模型回答
     */
    String chat(String question);
}
