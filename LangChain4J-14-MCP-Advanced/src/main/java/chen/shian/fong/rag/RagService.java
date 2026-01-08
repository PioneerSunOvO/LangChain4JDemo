package chen.shian.fong.rag;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * RAG 实战服务：Easy / Naive / Advanced。
 *
 * <p>
 * Easy: 通过 ContentRetriever 自动拼接上下文。
 * Naive: 手工完成向量检索 + 拼接 Prompt。
 * Advanced: 查询改写 + 多源检索 + 重排。
 * </p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Slf4j
@Service
public class RagService
{
    private final ChatModel chatModel;
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> ragMainStore;
    private final InMemoryEmbeddingStore<TextSegment> ragFaqStore;

    public RagService(ChatModel chatModel,
                      EmbeddingModel embeddingModel,
                      @Qualifier("ragMainStore") InMemoryEmbeddingStore<TextSegment> ragMainStore,
                      @Qualifier("ragFaqStore") InMemoryEmbeddingStore<TextSegment> ragFaqStore)
    {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
        this.ragMainStore = ragMainStore;
        this.ragFaqStore = ragFaqStore;
    }

    /**
     * Easy RAG：LangChain4j 自动处理检索 + 拼接上下文。
     */
    public String easyRag(String question)
    {
        ContentRetriever retriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(ragMainStore)
                .embeddingModel(embeddingModel)
                .maxResults(4)
                .minScore(0.6)
                .build();

        RagAssistant assistant = AiServices.builder(RagAssistant.class)
                .chatModel(chatModel)
                .contentRetriever(retriever)
                .build();

        return assistant.chat(question);
    }

    /**
     * Naive RAG：手动检索并拼接上下文。
     */
    public String naiveRag(String question)
    {
        List<TextSegment> segments = search(ragMainStore, question, 4);
        String context = joinSegments(segments);

        String prompt = """
                你是一位资深 AI 助手，请基于给定资料回答问题。
                如果资料不足，请直接说明无法从资料中找到答案。

                已知资料：
                %s

                用户问题：%s
                """.formatted(context, question);

        return chatModel.generate(prompt).content().text();
    }

    /**
     * Advanced RAG：查询改写 + 多源检索 + 重排。
     */
    public String advancedRag(String question)
    {
        // 1. 查询改写（让检索更精确）
        String rewritten = rewriteQuestion(question);

        // 2. 多源检索
        List<EmbeddingMatch<TextSegment>> mainMatches = searchMatches(ragMainStore, rewritten, 6);
        List<EmbeddingMatch<TextSegment>> faqMatches = searchMatches(ragFaqStore, rewritten, 6);

        List<EmbeddingMatch<TextSegment>> merged = new ArrayList<>();
        merged.addAll(mainMatches);
        merged.addAll(faqMatches);

        // 3. 重排（简单的关键字重排 + 相似度分数）
        List<TextSegment> reranked = rerank(merged, rewritten, 4);
        String context = joinSegments(reranked);

        String prompt = """
                你是企业级知识助手，请基于上下文回答问题。
                要求：
                1) 回答时引用上下文中的事实。
                2) 如果上下文不足，请直接说明不知道。

                上下文：
                %s

                用户问题：%s
                """.formatted(context, question);

        return chatModel.generate(prompt).content().text();
    }

    private String rewriteQuestion(String question)
    {
        String prompt = """
                你是搜索检索优化助手，请把用户问题改写成检索关键词短语，输出不超过20个字：
                问题：%s
                """.formatted(question);

        return chatModel.generate(prompt).content().text();
    }

    private List<TextSegment> search(InMemoryEmbeddingStore<TextSegment> store, String query, int topK)
    {
        return searchMatches(store, query, topK).stream()
                .map(EmbeddingMatch::embedded)
                .toList();
    }

    private List<EmbeddingMatch<TextSegment>> searchMatches(InMemoryEmbeddingStore<TextSegment> store, String query, int topK)
    {
        Embedding queryEmbedding = embeddingModel.embed(query).content();

        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(topK)
                .minScore(0.5)
                .build();

        EmbeddingSearchResult<TextSegment> result = store.search(request);
        return result.matches();
    }

    private List<TextSegment> rerank(List<EmbeddingMatch<TextSegment>> matches, String query, int topK)
    {
        List<String> queryTokens = tokenize(query);

        return matches.stream()
                .map(match -> new RankedSegment(match.embedded(), scoreWithOverlap(match, queryTokens)))
                .sorted(Comparator.comparingDouble(RankedSegment::score).reversed())
                .limit(topK)
                .map(RankedSegment::segment)
                .toList();
    }

    private double scoreWithOverlap(EmbeddingMatch<TextSegment> match, List<String> queryTokens)
    {
        Set<String> segmentTokens = tokenize(match.embedded().text()).stream().collect(Collectors.toSet());
        long overlap = queryTokens.stream().filter(segmentTokens::contains).count();
        return match.score() + (overlap * 0.05);
    }

    private List<String> tokenize(String text)
    {
        return List.of(text.toLowerCase(Locale.ROOT).split("\\s+"));
    }

    private String joinSegments(List<TextSegment> segments)
    {
        if (segments.isEmpty())
        {
            return "（暂无检索到的上下文）";
        }

        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < segments.size(); index++)
        {
            builder.append("片段").append(index + 1).append(": ")
                    .append(segments.get(index).text())
                    .append("\n");
        }
        return builder.toString();
    }

    private record RankedSegment(TextSegment segment, double score)
    {
    }
}
