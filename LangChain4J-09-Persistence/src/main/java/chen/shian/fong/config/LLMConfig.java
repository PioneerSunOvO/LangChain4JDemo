package chen.shian.fong.config;

import chen.shian.fong.service.ChatPersistenceAssistant;
import chen.shian.fong.service.HistoryAssistant;
import chen.shian.fong.service.LawAssistant;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.Data;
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

    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;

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

    @Bean("xioamiLawModel")
    public LawAssistant xioamiLawModel()
    {
        return AiServices.builder(LawAssistant.class)
                         .chatModel(xiaomiModel())
                         .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                         .build();
    }

    @Bean("xioamiHistoryModel")
    public HistoryAssistant xioamiHistoryModel()
    {
        return AiServices.builder(HistoryAssistant.class)
                         .chatModel(xiaomiModel())
                         .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                         .build();
    }

    @Bean
    public ChatPersistenceAssistant chatMemoryAssistant(@Qualifier("xiaomi") ChatModel chatModel)
    {

        ChatMemoryProvider chatMemoryProvider = memoryId -> MessageWindowChatMemory.builder()
                                                                                   .id(memoryId)
                                                                                   .maxMessages(1000)
                                                                                   .chatMemoryStore(redisChatMemoryStore)
                                                                                   .build();

        return AiServices.builder(ChatPersistenceAssistant.class)
                         .chatModel(chatModel)
                         .chatMemoryProvider(chatMemoryProvider)
                         .build();
    }
}
