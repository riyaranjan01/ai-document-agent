package com.riya.aidocumentagent.document;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final PdfTextExtractor pdfTextExtractor;
    private final DocumentRepository documentRepository;
    private final RecursiveTextChunker textChunker;
    private final DocumentChunkRepository chunkRepository;
    private final DocumentEmbeddingService documentEmbeddingService;

   public DocumentController(
        PdfTextExtractor pdfTextExtractor,
        DocumentRepository documentRepository,
        RecursiveTextChunker textChunker,
        DocumentChunkRepository chunkRepository,
        DocumentEmbeddingService documentEmbeddingService) {

            this.pdfTextExtractor = pdfTextExtractor;
            this.documentRepository = documentRepository;
            this.textChunker = textChunker;
            this.chunkRepository = chunkRepository;
            this.documentEmbeddingService = documentEmbeddingService;
        }

    @PostMapping
    public ResponseEntity<Document> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("allowedRoles") String allowedRoles)
            throws Exception {

        String content =
                pdfTextExtractor.extractText(file);

        Document document =
                new Document(
                        file.getOriginalFilename(),
                        file.getContentType(),
                        content,
                        "user1"
                );

        Set<String> roles =
                new HashSet<>();

        for (String role : allowedRoles.split(",")) {
            roles.add(role.trim().toUpperCase());
        }

        document.setAllowedRoles(roles);

        Document savedDocument =
                documentRepository.save(document);

        List<String> chunks =
                textChunker.splitText(content);

        List<DocumentChunk> documentChunks =
                new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            DocumentChunk documentChunk =
                    new DocumentChunk(
                            savedDocument,
                            i,
                            chunks.get(i)
                    );

            documentChunks.add(documentChunk);
        }

        chunkRepository.saveAll(documentChunks);

        documentEmbeddingService.embedDocument(
                savedDocument.getId()
        );

        return ResponseEntity.ok(savedDocument);
    }
}