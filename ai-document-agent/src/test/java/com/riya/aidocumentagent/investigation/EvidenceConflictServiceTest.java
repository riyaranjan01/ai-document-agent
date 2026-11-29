package com.riya.aidocumentagent.investigation;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceConflictServiceTest {

    private final EvidenceConflictService service =
            new EvidenceConflictService();

    @Test
    void shouldDetectConflict() {

        Document document1 =
                new Document(
                        "Customers can cancel up to 24 hours before check-in."
                );

        Document document2 =
                new Document(
                        "Customers can cancel up to 48 hours before check-in."
                );

        boolean result =
                service.hasConflict(
                        List.of(document1, document2)
                );

        assertTrue(result);
    }

    @Test
    void shouldNotDetectConflictForSingleDocument() {

        Document document =
                new Document(
                        "Customers can cancel up to 24 hours before check-in."
                );

        boolean result =
                service.hasConflict(
                        List.of(document)
                );

        assertFalse(result);
    }
}