package chen.shian.fong.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * LangChain4j 模型配置。
 *
 * <p>通过 application.yml 配置模型参数，避免在代码中硬编码。</p>
 *
 * @author i Seeing.
 * @since 2026-01-05
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "lang-chain4j")
public class LLMConfig
{
    @NestedConfigurationProperty
    private LLMConfigProperties chat;

    @NestedConfigurationProperty
    private LLMConfigProperties embedding;

    @Data
    public static class LLMConfigProperties
    {
        /**
         * API Key，建议通过环境变量注入。
         */
        private String apiKey;

        /**
         * 模型名称。
         */
        private String model;

        /**
         * OpenAI 兼容服务的 Base URL。
         */
        private String url;
    }

    /**
     * 普通对话模型（非流式）。
     */
    @Bean
    public ChatModel chatModel()
    {
        return OpenAiChatModel.builder()
                              .apiKey(chat.getApiKey())
                              .modelName(chat.getModel())
                              .baseUrl(chat.getUrl())
                              .timeout(Duration.ofMinutes(2))
                              .build();
    }

    /**
     * 流式对话模型（用于 SSE 或 WebFlux 流式返回）。
     */
    @Bean
    public StreamingChatModel streamingChatModel()
    {
        return OpenAiStreamingChatModel.builder()
                                       .apiKey(chat.getApiKey())
                                       .modelName(chat.getModel())
                                       .baseUrl(chat.getUrl())
                                       .timeout(Duration.ofMinutes(2))
                                       .build();
    }

    /**
     * 向量化模型。
     */
    @Bean
    public EmbeddingModel embeddingModel()
    {
        return OpenAiEmbeddingModel.builder()
                                   .apiKey(embedding.getApiKey())
                                   .modelName(embedding.getModel())
                                   .baseUrl(embedding.getUrl())
                                   .timeout(Duration.ofMinutes(2))
                                   .build();
    }

    /**
     * 主知识库向量存储。
     */
    @Bean("ragMainStore")
    public InMemoryEmbeddingStore<TextSegment> ragMainStore()
    {
        return new InMemoryEmbeddingStore<>();
    }

    /**
     * FAQ/多源知识库向量存储。
     */
    @Bean("ragFaqStore")
    public InMemoryEmbeddingStore<TextSegment> ragFaqStore()
    {
        return new InMemoryEmbeddingStore<>();
    }
}
