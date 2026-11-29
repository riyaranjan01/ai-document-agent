package com.riya.aidocumentagent.document;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecursiveTextChunker {

    private final int chunkSize = 500;
    private final int overlap = 100;

    public List<String> splitText(String text) {

        List<String> chunks = new ArrayList<>();

        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }

        text = text.trim();

        if (text.length() <= chunkSize) {
            chunks.add(text);
            return chunks;
        }

        splitRecursively(text, chunks);

        return chunks;
    }

    private void splitRecursively(String text, List<String> chunks) {

        if (text.length() <= chunkSize) {
            chunks.add(text.trim());
            return;
        }

        int splitPosition = findSplitPosition(text);

        String currentChunk = text.substring(0, splitPosition).trim();

        if (!currentChunk.isEmpty()) {
            chunks.add(currentChunk);
        }

        int nextStart = Math.max(0, splitPosition - overlap);

        String remainingText = text.substring(nextStart).trim();

        if (!remainingText.isEmpty()) {
            splitRecursively(remainingText, chunks);
        }
    }

    private int findSplitPosition(String text) {

        int limit = Math.min(chunkSize, text.length());

        int position = text.lastIndexOf("\n\n", limit);

        if (position > 0) {
            return position;
        }

        position = text.lastIndexOf("\n", limit);

        if (position > 0) {
            return position;
        }

        position = text.lastIndexOf(". ", limit);

        if (position > 0) {
            return position + 1;
        }

        position = text.lastIndexOf(" ", limit);

        if (position > 0) {
            return position;
        }

        return chunkSize;
    }
}