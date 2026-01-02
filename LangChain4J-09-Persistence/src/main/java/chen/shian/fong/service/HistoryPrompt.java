package chen.shian.fong.service;

import dev.langchain4j.model.input.structured.StructuredPrompt;
import lombok.Data;

/**
 *
 * @author : 1Seeing.
 * @since : 2026-01-02 23:10
 */
@Data
@StructuredPrompt("根据中国{{legal}}历史，解答以下问题：{{question}}")
public class HistoryPrompt
{
    private String legal;
    private String question;
}
