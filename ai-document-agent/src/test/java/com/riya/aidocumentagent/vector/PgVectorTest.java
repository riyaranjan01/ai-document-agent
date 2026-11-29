package com.riya.aidocumentagent.vector;

import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PgVectorTest {

    @Autowired
    private VectorStore vectorStore;

    @Test
    void shouldCreateVectorStore() {

        assertNotNull(vectorStore);

        System.out.println(
                "VectorStore implementation: "
                        + vectorStore.getClass().getName()
        );
    }
}