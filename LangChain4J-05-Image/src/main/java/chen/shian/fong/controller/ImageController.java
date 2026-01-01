package chen.shian.fong.controller;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.JsonUtils;
import dev.langchain4j.community.model.dashscope.WanxImageModel;
import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;

/**
 *
 * @author : i Seeing.
 * @since : 2026-01-01
 */
@Slf4j
@RestController
@RequestMapping("/langchain4j/image")
public class ImageController
{
    @Resource(name = "deepseek")
    private OpenAiChatModel deepseek;

    @Resource(name = "xiaomi")
    private OpenAiChatModel xiaomi;

    @Resource(name = "qwen")
    private OpenAiChatModel qwen;

    @Resource(name = "wanxImageModel")
    private WanxImageModel wanxImageModel;

    @Value("classpath:static/images/mi.jpg")
    private org.springframework.core.io.Resource resource;//import org.springframework.core.io.Resource;

    @SneakyThrows
    @RequestMapping("/read")
    public String readImage(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        // 第一步，图片转码：通过Base64编码将图片转化为字符串
        byte[] contentAsByteArray = resource.getContentAsByteArray();
        String base64Str = Base64.getEncoder()
                                 .encodeToString(contentAsByteArray);

        // 第二步，提示词指定：结合ImageContent和TextContent一起发送到模型进行处理。
        UserMessage userMessage = UserMessage.from(
                TextContent.from("从下面图片种获取来源网站名称，股价走势和5月30号股价"),
                ImageContent.from(base64Str, "image/jpg"));

        // 第三步，API调用：使用OpenAiChatModel来构建请求，并通过chat()方法调用模型。
        //请求内容包括文本提示和图片，模型会根据输入返回分析结果。
        ChatResponse chatResponse = qwen.chat(userMessage);

        //第四步，解析与输出：从ChatResponse中获取AI大模型的回复，打印出处理后的结果。
        String result = chatResponse.aiMessage()
                                    .text();

        log.info("AI回复：{}", result);

        return result;
    }

    @SneakyThrows
    @RequestMapping("/generateSimpleImage")
    public String generateImage(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        log.info("wanxImageModel：{}", wanxImageModel);

        Response<Image> response = wanxImageModel.generate("猫咪");

        return response.toString();
    }

    @SneakyThrows
    @RequestMapping("/generateComplexImage")
    public String generateComplexImage(@RequestParam(value = "question", defaultValue = "你是谁") String question)
    {
        log.info("wanxImageModel：{}", wanxImageModel);

        String prompt = "近景镜头，18岁的中国女孩，旗袍服饰，正面看着镜头，优雅的服装，室外，电影级光照，半身特写，精致的淡妆，锐利的边缘。";

        ImageSynthesisParam param =
                ImageSynthesisParam.builder()
                                   .apiKey("sk-c3a42123686b430eab76bacc4ed8bee8")
                                   .model(ImageSynthesis.Models.WANX_V1)
                                   .prompt(prompt)
                                   .style("<watercolor>")
                                   .n(1)
                                   .size("1024*1024")
                                   .build();
        ImageSynthesis imageSynthesis = new ImageSynthesis();
        ImageSynthesisResult result = null;

        try
        {
            log.info("---sync call, please wait a moment----");
            result = imageSynthesis.call(param);
        } catch (ApiException | NoApiKeyException e)
        {
            throw new RuntimeException(e.getMessage());
        }

        return JsonUtils.toJson(result);
    }

}
