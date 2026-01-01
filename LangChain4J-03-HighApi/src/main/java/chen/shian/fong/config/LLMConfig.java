package chen.shian.fong.config;

import chen.shian.fong.service.ChatAssistant;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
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

    // High-Api https://docs.langchain4j.dev/tutorials/ai-services#simplest-ai-service
    @Bean
    public ChatAssistant chatAssistant(@Qualifier("xiaomi") ChatModel chatModel)
    {
        return AiServices.create(ChatAssistant.class, chatModel);
    }


}
