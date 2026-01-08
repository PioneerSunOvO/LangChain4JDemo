package chen.shian.fong.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * RAG 知识库初始化。
 *
 * <p>启动时加载 classpath 下的示例文档并写入向量存储。</p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Slf4j
@Component
public class RagDataInitializer
{
    private final EmbeddingModel embeddingModel;
    private final InMemoryEmbeddingStore<TextSegment> ragMainStore;
    private final InMemoryEmbeddingStore<TextSegment> ragFaqStore;

    public RagDataInitializer(EmbeddingModel embeddingModel,
                              @Qualifier("ragMainStore") InMemoryEmbeddingStore<TextSegment> ragMainStore,
                              @Qualifier("ragFaqStore") InMemoryEmbeddingStore<TextSegment> ragFaqStore)
    {
        this.embeddingModel = embeddingModel;
        this.ragMainStore = ragMainStore;
        this.ragFaqStore = ragFaqStore;
    }

    /**
     * 读取示例知识库并写入向量存储。
     */
    @PostConstruct
    public void loadKnowledgeBase()
    {
        ingestResource("rag/main-knowledge.md", ragMainStore);
        ingestResource("rag/faq.md", ragFaqStore);
        log.info("RAG knowledge base initialized.");
    }

    private void ingestResource(String path, InMemoryEmbeddingStore<TextSegment> store)
    {
        try
        {
            ClassPathResource resource = new ClassPathResource(path);
            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

            // Document.from 用于创建 LangChain4j 文档对象
            Document document = Document.from(content);

            EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                    .embeddingStore(store)
                    .embeddingModel(embeddingModel)
                    .build();

            ingestor.ingest(document);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("加载 RAG 知识库失败: " + path, e);
        }
    }
}
