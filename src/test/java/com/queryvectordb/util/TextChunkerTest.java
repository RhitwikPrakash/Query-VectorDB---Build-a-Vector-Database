package com.queryvectordb.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextChunkerTest {

    private final TextChunker textChunker = new TextChunker();

    @Test
    void keepsShortTextInOneChunk() {
        List<String> chunks = textChunker.chunk(
                "Vector   databases store embeddings"
        );

        assertEquals(1, chunks.size());
        assertEquals(
                "Vector databases store embeddings",
                chunks.get(0)
        );
    }

    @Test
    void createsOverlappingChunksForLongText() {
        String text = createNumberedWords(300);

        List<String> chunks = textChunker.chunk(text);

        assertEquals(2, chunks.size());
        assertEquals(250, countWords(chunks.get(0)));
        assertEquals(80, countWords(chunks.get(1)));
        assertEquals("word221", chunks.get(1).split(" ")[0]);
    }

    @Test
    void rejectsBlankText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> textChunker.chunk("   ")
        );
    }

    private String createNumberedWords(int wordCount) {
        StringBuilder text = new StringBuilder();

        for (int number = 1; number <= wordCount; number++) {
            if (!text.isEmpty()) {
                text.append(" ");
            }

            text.append("word").append(number);
        }

        return text.toString();
    }

    private int countWords(String text) {
        return text.split(" ").length;
    }
}
