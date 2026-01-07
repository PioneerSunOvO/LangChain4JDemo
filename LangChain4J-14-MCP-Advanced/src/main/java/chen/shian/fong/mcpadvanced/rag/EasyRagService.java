package chen.shian.fong.mcpadvanced.rag;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.service.AiServices;
import org.springframework.stereotype.Service;

@Service
public class EasyRagService {

    public interface Assistant {
        String chat(String question);
    }

    private final Assistant assistant;

    public EasyRagService(ChatLanguageModel chatLanguageModel, RetrievalAugmentor retrievalAugmentor) {
        this.assistant = AiServices.builder(Assistant.class)
                .chatLanguageModel(chatLanguageModel)
                .retrievalAugmentor(retrievalAugmentor)
                .build();
    }

    public String ask(String question) {
        return assistant.chat(question);
    }
}
