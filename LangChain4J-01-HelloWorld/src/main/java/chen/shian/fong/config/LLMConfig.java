package chen.shian.fong.config;

import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Configuration
@ConfigurationProperties(prefix = "lang-chain4j")
public class LLMConfig
{
    @NestedConfigurationProperty
    private LLMConfigProperties deepseek = new LLMConfigProperties();

    @NestedConfigurationProperty
    private LLMConfigProperties xiaomi = new LLMConfigProperties();

    @Data
    static class LLMConfigProperties
    {
        // 从配置文件中读取配置信息
        private String apiKey;

        private String model;

        private String url;
    }


    @Bean("deepseek")
    public OpenAiChatModel deepseek()
    {
        return OpenAiChatModel.builder()
                .apiKey(deepseek.getApiKey())
                .modelName(deepseek.getModel())
                .baseUrl(deepseek.getUrl())
                .build();
    }

    @Bean("xiaomi")
    public OpenAiChatModel xiaomi()
    {
        return OpenAiChatModel.builder()
                .apiKey(xiaomi.getApiKey())
                .modelName(xiaomi.getModel())
                .baseUrl(xiaomi.getUrl())
                .build();
    }


}
