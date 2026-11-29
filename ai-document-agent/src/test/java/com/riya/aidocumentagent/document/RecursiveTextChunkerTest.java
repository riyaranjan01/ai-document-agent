package com.riya.aidocumentagent.document;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecursiveTextChunkerTest {

    private final RecursiveTextChunker chunker =
            new RecursiveTextChunker();

    @Test
    void shouldReturnSingleChunkForShortText() {

        String text = "This is a short document.";

        List<String> chunks = chunker.splitText(text);

        assertEquals(1, chunks.size());
        assertEquals(text, chunks.get(0));
    }

    @Test
    void shouldCreateMultipleChunksForLongText() {

        String text = "This is a sentence about bookings. ".repeat(40);

        List<String> chunks = chunker.splitText(text);

        assertTrue(chunks.size() > 1);

        for (String chunk : chunks) {
            assertTrue(chunk.length() <= 500);
        }
    }

    @Test
    void shouldMaintainOverlapBetweenChunks() {

        String text = "This is a sentence about bookings. ".repeat(40);

        List<String> chunks = chunker.splitText(text);

        assertTrue(chunks.size() > 1);

        String firstChunk = chunks.get(0);
        String secondChunk = chunks.get(1);

        String expectedOverlap =
                firstChunk.substring(firstChunk.length() - 20);

        assertTrue(secondChunk.contains(expectedOverlap));
    }
}