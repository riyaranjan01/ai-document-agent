package com.riya.aidocumentagent.document;

import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class DocumentEmbeddingServiceTest {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository chunkRepository;

    @Autowired
    private DocumentEmbeddingService embeddingService;

    @Autowired
    private VectorStore vectorStore;

    @Test
    void shouldEmbedDocumentChunks() {

        Document document = new Document(
                "embedding-test.pdf",
                "application/pdf",
                "Booking cancellation policy."
        );

        Document savedDocument = documentRepository.save(document);

        DocumentChunk chunk = new DocumentChunk(
                savedDocument,
                0,
                "Customers can cancel a booking up to 24 hours before check-in."
        );

        chunkRepository.save(chunk);

        assertDoesNotThrow(
                () -> embeddingService.embedDocument(savedDocument.getId())
        );
    }
}