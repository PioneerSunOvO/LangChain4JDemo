package chen.shian.fong.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Qdrant 配置类
 * @author : 1Seeing.
 * @since : 2026-01-03 14:33
 */
@Configuration
public class QdrantConfig {

    @Value("${lang-chain4j.qdrant.host}")
    private String host;

    @Value("${lang-chain4j.qdrant.port}")
    private int port;

    @Value("${lang-chain4j.qdrant.api-key:}") // 默认为空
    private String apiKey;

    @Value("${lang-chain4j.qdrant.collection-name}")
    private String collectionName;

    @Value("${lang-chain4j.qdrant.use-tls:false}")
    private boolean useTls;

    /**
     * 配置 Qdrant 向量存储 (Embedding Store)
     * 作用：存储和检索向量数据
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return QdrantEmbeddingStore.builder()
                                   .host(host)
                                   .port(port)
                                   .apiKey(apiKey.isEmpty() ? null : apiKey)
                                   .collectionName(collectionName)
                                   .useTls(useTls)
                                   .build();
    }

    @Bean
    public QdrantClient qdrantClient()
    {
        QdrantGrpcClient.Builder grpcClientBuilder =
            QdrantGrpcClient.newBuilder(host, port, !apiKey.isEmpty());
        return new QdrantClient(grpcClientBuilder.build());
    }
}
