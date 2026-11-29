package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FallbackInvestigationReasoningService {

    private final InvestigationConclusionService fallbackService;

    public FallbackInvestigationReasoningService(
            InvestigationConclusionService fallbackService) {

        this.fallbackService = fallbackService;
    }

    public String generateFallbackConclusion(
            String question,
            List<Document> evidence) {

        return fallbackService.generateConclusion(
                question,
                evidence
        );
    }
}