package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;

import java.util.List;

public interface InvestigationReasoningService {

    String generateConclusion(
            String question,
            List<Document> evidence);
}