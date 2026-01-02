package chen.shian.fong.config;

import chen.shian.fong.service.ChatAssistant;
import chen.shian.fong.service.ChatMemoryAssistant;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;
import dev.langchain4j.service.AiServices;
import lombok.Data;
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

    @Bean("streamAiService")
    public ChatAssistant streamAiService()
    {
        return AiServices.builder(ChatAssistant.class)
                .streamingChatModel(xiaomiStreamingModel())
                .build();
    }


    @Bean("windowChatMemoryStreamAiService")
    public ChatMemoryAssistant memoryStreamAiService()
    {
        return AiServices.builder(ChatMemoryAssistant.class)
                .streamingChatModel(xiaomiStreamingModel())
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();
    }

    @Bean("tokenChatMemoryStreamAiService")
    public ChatMemoryAssistant memoryAiService()
    {
        OpenAiTokenCountEstimator openAiTokenCountEstimator = new OpenAiTokenCountEstimator("gpt-4");
        return AiServices.builder(ChatMemoryAssistant.class)
                .streamingChatModel(xiaomiStreamingModel())
                .chatMemoryProvider(memoryId -> TokenWindowChatMemory.withMaxTokens(10000, openAiTokenCountEstimator))
                .build();
    }
}
