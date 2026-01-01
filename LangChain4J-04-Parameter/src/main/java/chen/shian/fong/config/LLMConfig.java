package chen.shian.fong.config;

import cn.hutool.core.util.IdUtil;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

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
                              .logRequests(true)
                              .logResponses(true)
                              .listeners(List.of(new CustomListener()))
                              .maxRetries(2)
                              .timeout(Duration.ofSeconds(5))
                              .build();
    }

    @Bean("xiaomi")
    public OpenAiChatModel xiaomiModel()
    {
        return OpenAiChatModel.builder()
                              .apiKey(xiaomi.getApiKey())
                              .modelName(xiaomi.getModel())
                              .baseUrl(xiaomi.getUrl())
                              .logRequests(true)
                              .logResponses(true)
                              .listeners(List.of(new CustomListener()))
                              .maxRetries(2)
                              .timeout(Duration.ofSeconds(5))
                              .build();
    }

    @Slf4j
    static class CustomListener implements ChatModelListener
    {
        @Override
        public void onRequest(ChatModelRequestContext requestContext)
        {

            // onRequest配置的k:v键值对，在onResponse阶段可以获得，上下文传递参数好用
            String uuidValue = IdUtil.simpleUUID();
            requestContext.attributes()
                          .put("TraceID", uuidValue);
            log.info("请求参数requestContext:{}", requestContext + "\t" + uuidValue);
        }

        @Override
        public void onResponse(ChatModelResponseContext responseContext)
        {
            Object object = responseContext.attributes()
                                           .get("TraceID");

            log.info("返回结果responseContext:{}", object);
        }

        @Override
        public void onError(ChatModelErrorContext errorContext)
        {
            log.error("请求异常ChatModelErrorContext:{}", errorContext);
        }
    }

}
