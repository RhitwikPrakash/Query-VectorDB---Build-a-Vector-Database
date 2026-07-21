package com.queryvectordb.service;

import com.queryvectordb.client.LanguageModelClient;
import com.queryvectordb.dto.QuestionRequest;
import com.queryvectordb.dto.RagResponse;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final DocumentService documentService;
    private final LanguageModelClient languageModelClient;

    public RagService(
            DocumentService documentService,
            LanguageModelClient languageModelClient) {

        this.documentService = documentService;
        this.languageModelClient = languageModelClient;
    }

    public RagResponse ask(QuestionRequest request) {
        validateRequest(request);

        List<SearchResult> sources = documentService.searchChunks(
                request.getQuestion(),
                request.getLimit()
        );

        String prompt = buildPrompt(request.getQuestion(), sources);
        String answer = languageModelClient.generate(prompt);

        return new RagResponse(answer, sources);
    }

    private String buildPrompt(
            String question,
            List<SearchResult> sources) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are a helpful document assistant.\n");
        prompt.append("Answer only from the context below.\n");
        prompt.append(
                "If the context does not contain the answer, say: "
        );
        prompt.append("I do not have enough information.\n\n");
        prompt.append("Context:\n");

        if (sources.isEmpty()) {
            prompt.append("No relevant document context was found.\n");
        } else {
            for (int i = 0; i < sources.size(); i++) {
                VectorItem item = sources.get(i).getItem();
                Map<String, String> metadata = item.getMetadata();
                String title = metadata.getOrDefault(
                        "documentTitle",
                        "Unknown document"
                );

                prompt.append("[")
                        .append(i + 1)
                        .append("] ")
                        .append(title)
                        .append(": ")
                        .append(item.getText())
                        .append("\n");
            }
        }

        prompt.append("\nQuestion: ")
                .append(question)
                .append("\nAnswer:");

        return prompt.toString();
    }

    private void validateRequest(QuestionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Question request cannot be null");
        }

        if (request.getQuestion() == null
                || request.getQuestion().isBlank()) {

            throw new IllegalArgumentException("Question cannot be empty");
        }

        if (request.getLimit() <= 0) {
            throw new IllegalArgumentException(
                    "Retrieval limit must be greater than zero"
            );
        }
    }
}
