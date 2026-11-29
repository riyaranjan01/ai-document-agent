package com.riya.aidocumentagent.document;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LocalEmbeddingTest {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Test
    void shouldGenerateEmbedding() {

        String text = "Customers can cancel a booking up to 24 hours before check-in.";

        float[] embedding = embeddingModel.embed(text);

        assertNotNull(embedding);
        assertEquals(384, embedding.length);

        System.out.println("Embedding dimensions: " + embedding.length);
        System.out.println("First value: " + embedding[0]);
    }
}