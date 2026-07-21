package com.queryvectordb.util;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {

    private static final int CHUNK_SIZE = 250;
    private static final int CHUNK_OVERLAP = 30;

    public List<String> chunk(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Document text cannot be empty");
        }

        String[] words = text.trim().split("\\s+");
        List<String> chunks = new ArrayList<>();
        int stepSize = CHUNK_SIZE - CHUNK_OVERLAP;

        for (int start = 0; start < words.length; start = start + stepSize) {
            int end = Math.min(start + CHUNK_SIZE, words.length);
            StringBuilder chunkBuilder = new StringBuilder();

            for (int i = start; i < end; i++) {
                if (!chunkBuilder.isEmpty()) {
                    chunkBuilder.append(" ");
                }

                chunkBuilder.append(words[i]);
            }

            chunks.add(chunkBuilder.toString());

            if (end == words.length) {
                break;
            }
        }

        return chunks;
    }
}
