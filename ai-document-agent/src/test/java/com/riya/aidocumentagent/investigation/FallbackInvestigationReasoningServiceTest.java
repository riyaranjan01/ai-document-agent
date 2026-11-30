package com.riya.aidocumentagent.investigation;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FallbackInvestigationReasoningServiceTest {

    private final InvestigationConclusionService conclusionService =
            new InvestigationConclusionService();

    private final FallbackInvestigationReasoningService service =
            new FallbackInvestigationReasoningService(
                    conclusionService
            );

    @Test
    void shouldGenerateFallbackConclusionFromEvidence() {

        Document document =
                new Document(
                        "Customers can cancel a booking up to 24 hours before check-in."
                );

        String result =
                service.generateFallbackConclusion(
                        "What is the cancellation policy?",
                        List.of(document)
                );

        assertNotNull(result);
        assertFalse(result.isBlank());
    }

    @Test
    void shouldHandleEmptyEvidence() {

        String result =
                service.generateFallbackConclusion(
                        "What is the cancellation policy?",
                        List.of()
                );

        assertNotNull(result);
        assertTrue(
                result.toLowerCase().contains("insufficient")
                        || result.toLowerCase().contains("cannot")
        );
    }
}