package chen.shian.fong.config;

import chen.shian.fong.service.ChatAssistant;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "lang-chain4j")
public class LLMConfig
{
    @NestedConfigurationProperty
    private LLMConfigProperties deepseek;

    @NestedConfigurationProperty
    private LLMConfigProperties xiaomi;

    @NestedConfigurationProperty
    private LLMConfigProperties qwen;

    @Data
    static class LLMConfigProperties
    {
        // 从配置文件中读取配置信息
        private String apiKey;

        private String model;

        private String url;
    }


    @Bean("deepseek")
    public OpenAiChatModel deepseekModel()
    {
        return OpenAiChatModel.builder()
                              .apiKey(deepseek.getApiKey())
                              .modelName(deepseek.getModel())
                              .baseUrl(deepseek.getUrl())
                              .build();
    }

    @Bean("xiaomi")
    public OpenAiChatModel xiaomiModel()
    {
        return OpenAiChatModel.builder()
                              .apiKey(xiaomi.getApiKey())
                              .modelName(xiaomi.getModel())
                              .baseUrl(xiaomi.getUrl())
                              .build();
    }

    @Bean("qwen")
    public OpenAiChatModel qwenModel()
    {
        return OpenAiChatModel.builder()
                              .apiKey(qwen.getApiKey())
                              .modelName(qwen.getModel())
                              .baseUrl(qwen.getUrl())
                              .build();
    }

    @Bean("deepseekStreaming")
    public StreamingChatModel deepseekStreamingModel()
    {
        return OpenAiStreamingChatModel.builder()
                                       .apiKey(deepseek.getApiKey())
                                       .modelName(deepseek.getModel())
                                       .baseUrl(deepseek.getUrl())
                                       .build();
    }

    @Bean("xiaomiStreaming")
    public StreamingChatModel xiaomiStreamingModel()
    {
        return OpenAiStreamingChatModel.builder()
                                       .apiKey(xiaomi.getApiKey())
                                       .modelName(xiaomi.getModel())
                                       .baseUrl(xiaomi.getUrl())
                                       .build();
    }

    @Bean("qwenStreaming")
    public StreamingChatModel qwenStreamingModel()
    {
        return OpenAiStreamingChatModel.builder()
                                       .apiKey(qwen.getApiKey())
                                       .modelName(qwen.getModel())
                                       .baseUrl(qwen.getUrl())
                                       .build();
    }

    /**
     * 需要预处理文档并将其存储在专门的嵌入存储（也称为矢量数据库）中。当用户提出问题时，这对于快速找到相关信息是必要的。
     * 我们可以使用我们支持的 15 多个嵌入存储中的任何一个，但为了简单起见，我们将使用内存中的嵌入存储：

     * https://docs.langchain4j.dev/integrations/embedding-stores/in-memory
     * @return
     */
    @Bean
    public InMemoryEmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }


    @Bean
    public ChatAssistant assistant(@Qualifier("xiaomi") ChatModel chatModel, EmbeddingStore<TextSegment> embeddingStore)
    {
        return AiServices.builder(ChatAssistant.class)
                         .chatModel(chatModel)
                         .chatMemory(MessageWindowChatMemory.withMaxMessages(50))
                         .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
                         .build();
    }

}
