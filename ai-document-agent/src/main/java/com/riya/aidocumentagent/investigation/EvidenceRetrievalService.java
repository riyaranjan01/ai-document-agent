package com.riya.aidocumentagent.investigation;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvidenceRetrievalService {

    private static final double MAX_DISTANCE = 0.80;

    private final VectorStore vectorStore;

    public EvidenceRetrievalService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> retrieveEvidence(
            String question,
            List<Long> authorizedDocumentIds) {

        if (authorizedDocumentIds == null
                || authorizedDocumentIds.isEmpty()) {

            return List.of();
        }

        String filterExpression =
                authorizedDocumentIds.stream()
                        .map(id -> "documentId == " + id)
                        .reduce((a, b) -> a + " OR " + b)
                        .orElse("");

        SearchRequest request =
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .filterExpression(filterExpression)
                        .build();

        List<Document> results =
                vectorStore.similaritySearch(request);

        return results.stream()
                .filter(document -> {
                    Object distance =
                            document.getMetadata().get("distance");

                    if (distance == null) {
                        return false;
                    }

                    return ((Number) distance).doubleValue()
                            <= MAX_DISTANCE;
                })
                .toList();
    }
}