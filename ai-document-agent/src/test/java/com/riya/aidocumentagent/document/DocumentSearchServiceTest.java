package com.riya.aidocumentagent.document;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class DocumentSearchServiceTest {

    @Autowired
    private DocumentSearchService searchService;

    @Autowired
    private VectorStore vectorStore;

    @Test
    void shouldFindRelevantDocument() {

        Document document = new Document(
                "Multithreading in Java allows multiple threads to execute concurrently within the same process.",
                Map.of(
                        "documentId", 9999L,
                        "chunkId", 9999L,
                        "chunkIndex", 0
                )
        );

        vectorStore.add(List.of(document));

        List<Document> results =
                searchService.search(
                        "What is multithreading in Java?",
                        9999L
                );

        assertFalse(results.isEmpty());

        System.out.println("Retrieved documents: " + results.size());

        for (Document result : results) {
            System.out.println("Content: " + result.getText());
            System.out.println("Metadata: " + result.getMetadata());
        }
    }
}