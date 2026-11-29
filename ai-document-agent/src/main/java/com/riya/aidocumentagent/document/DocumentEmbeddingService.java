package com.riya.aidocumentagent.document;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentEmbeddingService {

    private final DocumentChunkRepository chunkRepository;
    private final VectorStore vectorStore;

    public DocumentEmbeddingService(
            DocumentChunkRepository chunkRepository,
            VectorStore vectorStore) {
        this.chunkRepository = chunkRepository;
        this.vectorStore = vectorStore;
    }

    public void embedDocument(Long documentId) {

        List<DocumentChunk> chunks =
                chunkRepository.findByDocumentIdOrderByChunkIndex(documentId);

        List<Document> vectorDocuments = new ArrayList<>();

        for (DocumentChunk chunk : chunks) {

            Document document = new Document(chunk.getContent());

            document.getMetadata().put("documentId", documentId);
            document.getMetadata().put("chunkId", chunk.getId());
            document.getMetadata().put(
                    "chunkIndex",
                    chunk.getChunkIndex()
            );

            vectorDocuments.add(document);
        }

        vectorStore.add(vectorDocuments);
    }
}