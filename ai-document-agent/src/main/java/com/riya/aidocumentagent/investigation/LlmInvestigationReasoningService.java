package com.riya.aidocumentagent.investigation;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LlmInvestigationReasoningService
        implements InvestigationReasoningService  {

    private final ChatClient chatClient;

    public LlmInvestigationReasoningService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String generateConclusion(
            String question,
            List<Document> evidence) {

        StringBuilder evidenceText = new StringBuilder();

        for (Document document : evidence) {
            evidenceText.append(document.getText()).append("\n");
        }

       String prompt = """
        You are an evidence-based investigation assistant.

        Answer the user's question using ONLY the provided evidence.

        User question:
        %s

        Evidence:
        %s

        Instructions:
        - First determine whether the evidence contains information that directly
          or partially answers the question.
        - If the evidence contains relevant information, use it to answer the question.
        - Do not say that the evidence is insufficient merely because it does not
          provide a complete textbook explanation.
        - Synthesize the relevant evidence into a clear and direct answer.
        - Do not invent facts that are not supported by the evidence.
        - Ignore irrelevant portions of the evidence.
        - If the evidence genuinely contains no information that can answer the
          question, explicitly say that the evidence is insufficient.
        - If the evidence contains conflicting facts, explicitly mention the conflict.

        Answer:
        """.formatted(question, evidenceText);

        return chatClient
                .prompt()
                .user(prompt)
                .call()
                .content();
    }
}