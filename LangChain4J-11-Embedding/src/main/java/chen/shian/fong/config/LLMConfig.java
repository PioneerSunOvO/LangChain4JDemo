package chen.shian.fong.config;

import chen.shian.fong.service.ChatAssistant;
import chen.shian.fong.service.FunctionAssistant;
import chen.shian.fong.service.InvoiceHandler;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolExecutor;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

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

    @NestedConfigurationProperty
    private LLMConfigProperties qwenEmbed;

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
                              .logRequests(true)
                              .logResponses(true)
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
     * @param chatModel
     * @description: Low Level Tool API https://docs.langchain4j.dev/tutorials/tools#low-level-tool-api
     * @author: 1Seeing.
     * @since: 2026-01-03 13:16
     * @return: chen.shian.fong.service.FunctionAssistant
     */
    @Bean("lowLevelTool")
    public FunctionAssistant lowLevelFunctionAssistant(@Qualifier("qwen") ChatModel chatModel)
    {
        // 工具说明 ToolSpecification
        ToolSpecification toolSpecification = ToolSpecification.builder()
                                                               .name("开具发票助手mock版")
                                                               .description("根据用户提交的开票信息，开具发票")
                                                               .parameters(JsonObjectSchema.builder()
                                                                                           .addStringProperty(
                                                                                                   "companyName",
                                                                                                   "公司名称")
                                                                                           .addStringProperty(
                                                                                                   "dutyNumber",
                                                                                                   "税号序列")
                                                                                           .addStringProperty("amount",
                                                                                                              "开票金额，保留两位有效数字")
                                                                                           .build())
                                                               .build();


        // 业务逻辑 ToolExecutor
        ToolExecutor toolExecutor = (toolExecutionRequest, memoryId) -> {
            log.info("toolExecutionRequest id: {}", toolExecutionRequest.id());
            log.info("toolExecutionRequest name: {}", toolExecutionRequest.name());
            String arguments = toolExecutionRequest.arguments();
            log.info("arguments1****》 " + arguments);
            return "开具成功";
        };

        return AiServices.builder(FunctionAssistant.class)
                         .chatModel(chatModel)
                         .tools(Map.of(toolSpecification, toolExecutor)) // Tools (Function Calling)
                         .build();
    }


    @Bean("highLevelTool")
    public FunctionAssistant highLevelFunctionAssistant(@Qualifier("qwen") ChatModel chatModel)
    {
        return AiServices.builder(FunctionAssistant.class)
                         .chatModel(chatModel)
                         .tools(new InvoiceHandler())
                         .build();
    }

    /**
     * 配置嵌入模型 (Embedding Model)
     * 作用：将文本转换为向量
     */
    @Bean
    public EmbeddingModel embeddingModel()
    {
        // 方案 A: 使用本地轻量级模型 (无需 API Key，下载模型文件可能需要时间)
//        return new AllMiniLmL6V2EmbeddingModel();

        // 方案 B: 使用 OpenAI 嵌入模型 (需要 API Key)
        return OpenAiEmbeddingModel.builder()
                                   .apiKey(qwenEmbed.getApiKey()) // 或从配置文件读取
                                   .modelName(qwenEmbed.getModel())
                                   .baseUrl(qwenEmbed.getUrl())
                                   .logRequests(true)
                                   .logResponses(true)
                                   .build();
    }

    @Bean
    public ChatAssistant chatAssistantWithRAG(@Qualifier("qwen") ChatModel chatModel,
                                              EmbeddingStore<TextSegment> embeddingStore,
                                              EmbeddingModel embeddingModel) {

        // 创建内容检索器，设定最大返回结果数为 3，最小相似度分数
        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                                                                          .embeddingStore(embeddingStore)
                                                                          .embeddingModel(embeddingModel)
                                                                          .maxResults(3)
                                                                          .minScore(0.7)
                                                                          .build();

        return AiServices.builder(ChatAssistant.class)
                         .chatModel(chatModel)
                         .contentRetriever(contentRetriever) // 注入检索器，实现 RAG
                         .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                         .build();
    }
}
