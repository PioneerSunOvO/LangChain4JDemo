package chen.shian.fong.controller;

import chen.shian.fong.service.ChatAssistant;
import chen.shian.fong.service.FunctionAssistant;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/embedding")
public class EmbeddingController
{
    @Resource(name = "deepseek")
    private OpenAiChatModel deepseek;

    @Resource(name = "xiaomi")
    private OpenAiChatModel xiaomi;

    @Resource(name = "qwen")
    private OpenAiChatModel qwen;

    @Resource(name = "deepseekStreaming")
    private StreamingChatModel deepseekStreaming;

    @Resource(name = "xiaomiStreaming")
    private StreamingChatModel xiaomiStreaming;

    @Resource(name = "qwenStreaming")
    private StreamingChatModel qwenStreaming;

    @Resource(name = "lowLevelTool")
    private FunctionAssistant lowLevelFunctionAssistant;

    @Resource(name = "highLevelTool")
    private FunctionAssistant highLevelFunctionAssistant;

    @Resource
    private EmbeddingModel embeddingModel;
    @Resource
    private QdrantClient qdrantClient;
    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;
    @Resource
    private ChatAssistant chatAssistant;

    /**
     * 文本向量化测试，看看形成向量后的文本
     * http://localhost:2011/langchain4j/embedding/embed
     * @return
     */
    @GetMapping(value = "/embed")
    public String embed()
    {
        String prompt = """
                   咏鸡
                鸡鸣破晓光，
                红冠映朝阳。
                金羽披霞彩，
                昂首步高岗。
                """;
        Response<Embedding> embeddingResponse = embeddingModel.embed(prompt);

        log.info("embedding: " + embeddingResponse.content().toString());

        return embeddingResponse.content().toString();
    }

    /**
     * 新建向量数据库实例和创建索引：test-qdrant
     * 类似mysql create database test-qdrant
     * http://localhost:2011/langchain4j/embedding/createCollection
     */
    @GetMapping(value = "/createCollection")
    public void createCollection()
    {
        var vectorParams = Collections.VectorParams.newBuilder()
                                                   .setDistance(Collections.Distance.Cosine)
                                                   .setSize(1024)
                                                   .build();
        qdrantClient.createCollectionAsync("lang-chain4j", vectorParams);
    }

    /*
     * @description:  向量数据库新增文本记录
     * *http://localhost:2011/langchain4j/embedding/add
     * @author: 1Seeing.
     * @since: 2026-01-03 15:14
     * @param null
     * @return: string
     */
    @GetMapping(value = "/add")
    public String add()
    {
        String prompt = """
                咏鸡
                鸡鸣破晓光，
                红冠映朝阳。
                金羽披霞彩，
                昂首步高岗。
                """;
        TextSegment segment1 = TextSegment.from(prompt);
        segment1.metadata().put("author", "ChenShianFong");
        Embedding embedding1 = embeddingModel.embed(segment1).content();
        String result = embeddingStore.add(embedding1, segment1);

        log.info(result);

        return result;
    }

    /**
     * @description: 查询向量数据库 http://localhost:2011/langchain4j/embedding/query1
     * @author: 1Seeing.
     * @since: 2026-01-03 15:19
     * @return: void
     */
    @GetMapping(value = "/query1")
    public String query1(@RequestParam("prompt") String prompt)
    {

//        Embedding queryEmbedding = embeddingModel.embed("咏鸡说的是什么").content();
//        EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
//                                                                              .queryEmbedding(queryEmbedding)
//                                                                              .maxResults(1)
//                                                                              .build();
//        EmbeddingSearchResult<TextSegment> searchResult = embeddingStore.search(embeddingSearchRequest);
//        log.info(searchResult.matches().get(0).embedded().text());
//        return searchResult.matches().get(0).embedded().text();

        String chat = chatAssistant.chat(prompt);
        log.info(chat);
        return chat;
    }

    @GetMapping(value = "/query2")
    public void query2(){
        Embedding queryEmbedding = embeddingModel.embed("咏鸡").content();

        EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                                                                              .queryEmbedding(queryEmbedding)
                                                                              .filter(metadataKey("author").isEqualTo("zzyy2"))
                                                                              .maxResults(1)
                                                                              .build();

        EmbeddingSearchResult<TextSegment> searchResult = embeddingStore.search(embeddingSearchRequest);

        log.info(searchResult.matches().get(0).embedded().text());
    }

}
