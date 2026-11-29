package com.riya.aidocumentagent.document;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentSearchService {

    private final VectorStore vectorStore;

    public DocumentSearchService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> search(
            String question,
            Long documentId) {

        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(5)
                .filterExpression(
                        "documentId == " + documentId
                )
                .build();

        return vectorStore.similaritySearch(request);
    }
}