package chen.shian.fong.mcpadvanced.rag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class AdvancedRagService {

    private final ChatLanguageModel chatLanguageModel;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> docsEmbeddingStore;
    private final EmbeddingStore<TextSegment> faqEmbeddingStore;

    public AdvancedRagService(
            ChatLanguageModel chatLanguageModel,
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> docsEmbeddingStore,
            @Qualifier("faqEmbeddingStore") EmbeddingStore<TextSegment> faqEmbeddingStore) {
        this.chatLanguageModel = chatLanguageModel;
        this.embeddingModel = embeddingModel;
        this.docsEmbeddingStore = docsEmbeddingStore;
        this.faqEmbeddingStore = faqEmbeddingStore;
    }

    public String answer(String question) {
        String transformedQuery = transformQuery(question);
        Embedding queryEmbedding = embeddingModel.embed(transformedQuery).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(6)
                .minScore(0.5)
                .build();

        List<EmbeddingMatch<TextSegment>> matches = new ArrayList<>();
        matches.addAll(docsEmbeddingStore.search(request).matches());
        matches.addAll(faqEmbeddingStore.search(request).matches());

        List<TextSegment> reranked = matches.stream()
                .sorted(Comparator.comparingDouble(EmbeddingMatch::score).reversed())
                .limit(6)
                .map(EmbeddingMatch::embedded)
                .collect(Collectors.toList());

        String context = reranked.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n"));

        String prompt = "你是企业知识库助手，需要在引用上下文基础上给出结论。\n"
                + "上下文:\n" + context + "\n"
                + "问题:" + question;
        return chatLanguageModel.generate(prompt);
    }

    private String transformQuery(String question) {
        String prompt = "请将问题改写为检索友好的短语，保留关键实体和时间。\n问题:" + question;
        return chatLanguageModel.generate(prompt);
    }
}
