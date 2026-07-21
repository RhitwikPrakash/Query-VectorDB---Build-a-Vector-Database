package com.queryvectordb.service;

import com.queryvectordb.client.LanguageModelClient;
import com.queryvectordb.dto.QuestionRequest;
import com.queryvectordb.dto.RagResponse;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RagServiceTest {

    @Test
    void returnsAnswerAndRetrievedSources() {
        DocumentService documentService = mock(DocumentService.class);
        LanguageModelClient languageModelClient =
                mock(LanguageModelClient.class);

        SearchResult source = createSource();

        when(documentService.searchChunks("What is RAG?", 3))
                .thenReturn(List.of(source));

        when(languageModelClient.generate(anyString()))
                .thenReturn("RAG uses retrieved context.");

        RagService ragService = new RagService(
                documentService,
                languageModelClient
        );

        QuestionRequest request = new QuestionRequest();
        request.setQuestion("What is RAG?");
        request.setLimit(3);

        RagResponse response = ragService.ask(request);

        assertEquals("RAG uses retrieved context.", response.getAnswer());
        assertEquals(1, response.getSources().size());
        assertEquals(10, response.getSources().get(0).getItem().getId());
    }

    @Test
    void buildsPromptWithQuestionAndContext() {
        DocumentService documentService = mock(DocumentService.class);
        LanguageModelClient languageModelClient =
                mock(LanguageModelClient.class);

        when(documentService.searchChunks("What is RAG?", 2))
                .thenReturn(List.of(createSource()));

        when(languageModelClient.generate(anyString()))
                .thenReturn("Answer");

        RagService ragService = new RagService(
                documentService,
                languageModelClient
        );

        QuestionRequest request = new QuestionRequest();
        request.setQuestion("What is RAG?");
        request.setLimit(2);

        ragService.ask(request);

        ArgumentCaptor<String> promptCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(languageModelClient).generate(promptCaptor.capture());

        String prompt = promptCaptor.getValue();

        assertTrue(prompt.contains("RAG Notes"));
        assertTrue(prompt.contains("Retrieved context improves answers."));
        assertTrue(prompt.contains("Question: What is RAG?"));
        assertTrue(prompt.contains("Answer only from the context"));
    }

    @Test
    void rejectsEmptyQuestion() {
        DocumentService documentService = mock(DocumentService.class);
        LanguageModelClient languageModelClient =
                mock(LanguageModelClient.class);

        RagService ragService = new RagService(
                documentService,
                languageModelClient
        );

        QuestionRequest request = new QuestionRequest();
        request.setQuestion(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> ragService.ask(request)
        );
    }

    private SearchResult createSource() {
        VectorItem item = new VectorItem(
                10,
                "Retrieved context improves answers.",
                "document",
                Map.of(
                        "documentTitle",
                        "RAG Notes",
                        "chunkIndex",
                        "0"
                ),
                new double[]{1.0, 2.0, 3.0}
        );

        return new SearchResult(item, 0.05);
    }
}
