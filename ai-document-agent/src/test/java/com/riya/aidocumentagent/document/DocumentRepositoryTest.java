package com.riya.aidocumentagent.document;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class DocumentRepositoryTest {

    @Autowired
    private DocumentRepository documentRepository;

    @Test
    void shouldSaveDocument() {

        Document document = new Document(
                "test-document.pdf",
                "application/pdf",
                "This is test document content."
        );

        Document savedDocument = documentRepository.save(document);

        assertNotNull(savedDocument.getId());
    }
}