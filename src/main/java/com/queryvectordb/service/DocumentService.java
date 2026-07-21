package com.queryvectordb.service;

import com.queryvectordb.client.EmbeddingClient;
import com.queryvectordb.distance.CosineDistance;
import com.queryvectordb.dto.DocumentRequest;
import com.queryvectordb.index.BruteForceIndex;
import com.queryvectordb.index.HnswIndex;
import com.queryvectordb.model.DocumentChunk;
import com.queryvectordb.model.SearchResult;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.repository.DocumentRepository;
import com.queryvectordb.session.ClientWorkspace;
import com.queryvectordb.session.ClientWorkspaceStore;
import com.queryvectordb.util.TextChunker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private static final int HNSW_MINIMUM_SIZE = 10;

    private final DocumentRepository documentRepository;
    private final TextChunker textChunker;
    private final EmbeddingClient embeddingClient;
    private final ClientWorkspaceStore workspaceStore;

    public DocumentService(
            DocumentRepository documentRepository,
            TextChunker textChunker,
            EmbeddingClient embeddingClient) {

        this(
                documentRepository,
                textChunker,
                embeddingClient,
                documentRepository.getWorkspaceStore()
        );
    }

    @Autowired
    public DocumentService(
            DocumentRepository documentRepository,
            TextChunker textChunker,
            EmbeddingClient embeddingClient,
            ClientWorkspaceStore workspaceStore) {

        this.documentRepository = documentRepository;
        this.textChunker = textChunker;
        this.embeddingClient = embeddingClient;
        this.workspaceStore = workspaceStore;
    }

    public synchronized List<DocumentChunk> insertDocument(
            DocumentRequest request) {

        validateDocumentRequest(request);

        List<String> texts = textChunker.chunk(request.getText());
        List<DocumentChunk> newChunks = new ArrayList<>();

        for (int chunkIndex = 0; chunkIndex < texts.size(); chunkIndex++) {
            String chunkText = texts.get(chunkIndex);
            double[] embedding = embeddingClient.createEmbedding(chunkText);

            DocumentChunk chunk = new DocumentChunk(
                    workspaceStore.currentWorkspace().nextDocumentId(),
                    request.getTitle(),
                    chunkText,
                    chunkIndex,
                    embedding
            );

            newChunks.add(chunk);
        }

        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getDocumentBruteForceIndex();
        HnswIndex hnswIndex = workspace.getDocumentHnswIndex();

        for (DocumentChunk chunk : newChunks) {
            VectorItem vectorItem = createVectorItem(chunk);
            bruteForceIndex.add(vectorItem);
            hnswIndex.add(vectorItem);
            documentRepository.save(chunk);
        }

        return newChunks;
    }

    public List<DocumentChunk> getAllChunks() {
        return documentRepository.findAll();
    }

    public DocumentChunk getChunk(int id) {
        return documentRepository.findById(id);
    }

    public synchronized boolean deleteChunk(int id) {
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getDocumentBruteForceIndex();
        HnswIndex hnswIndex = workspace.getDocumentHnswIndex();

        bruteForceIndex.remove(id);
        hnswIndex.remove(id);

        return documentRepository.deleteById(id);
    }

    public List<SearchResult> searchChunks(String query, int limit) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Search limit must be greater than zero"
            );
        }

        double[] queryEmbedding = embeddingClient.createEmbedding(query);
        CosineDistance distanceMetric = new CosineDistance();
        ClientWorkspace workspace = workspaceStore.currentWorkspace();
        BruteForceIndex bruteForceIndex =
                workspace.getDocumentBruteForceIndex();
        HnswIndex hnswIndex = workspace.getDocumentHnswIndex();

        if (documentRepository.size() < HNSW_MINIMUM_SIZE) {
            return bruteForceIndex.search(
                    queryEmbedding,
                    limit,
                    distanceMetric
            );
        }

        return hnswIndex.search(
                queryEmbedding,
                limit,
                distanceMetric
        );
    }

    private VectorItem createVectorItem(DocumentChunk chunk) {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("documentTitle", chunk.getDocumentTitle());
        metadata.put("chunkIndex", String.valueOf(chunk.getChunkIndex()));

        return new VectorItem(
                chunk.getId(),
                chunk.getText(),
                "document",
                metadata,
                chunk.getEmbedding()
        );
    }

    private void validateDocumentRequest(DocumentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Document request cannot be null");
        }

        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Document title cannot be empty");
        }

        if (request.getText() == null || request.getText().isBlank()) {
            throw new IllegalArgumentException("Document text cannot be empty");
        }
    }
}
