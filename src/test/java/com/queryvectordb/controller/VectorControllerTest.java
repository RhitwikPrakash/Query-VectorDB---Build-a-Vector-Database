package com.queryvectordb.controller;

import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.dto.SearchRequest;
import com.queryvectordb.dto.SearchResponse;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.model.VectorItem;
import com.queryvectordb.repository.VectorRepository;
import com.queryvectordb.service.VectorService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VectorControllerTest {

    @Test
    void completesTheVectorLifecycle() {
        VectorController controller = createController();

        VectorItem created = controller.insertVector(createInsertRequest());
        List<VectorItem> storedItems = controller.getAllVectors();
        SearchResponse searchResponse = controller.search(createSearchRequest());
        ResponseEntity<Void> deleteResponse = controller.deleteVector(1);

        assertEquals(1, created.getId());
        assertEquals(1, storedItems.size());
        assertEquals(1, searchResponse.getResults().size());
        assertEquals(1, searchResponse.getResults().get(0).getItem().getId());
        assertEquals(204, deleteResponse.getStatusCode().value());
        assertTrue(controller.getAllVectors().isEmpty());
    }

    @Test
    void returnsNotFoundForMissingVector() {
        VectorController controller = createController();

        ResponseEntity<VectorItem> response = controller.getVector(999);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void returnsStoredVectorById() {
        VectorController controller = createController();
        controller.insertVector(createInsertRequest());

        ResponseEntity<VectorItem> response = controller.getVector(1);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Binary Search Tree", response.getBody().getText());
    }

    private VectorController createController() {
        VectorRepository repository = new VectorRepository();
        VectorService service = new VectorService(
                repository,
                new VectorIndexManager()
        );

        return new VectorController(service);
    }

    private InsertVectorRequest createInsertRequest() {
        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(1);
        request.setText("Binary Search Tree");
        request.setCategory("computer-science");
        request.setMetadata(new HashMap<>());
        request.setEmbedding(new double[]{1.0, 2.0, 3.0});

        return request;
    }

    private SearchRequest createSearchRequest() {
        SearchRequest request = new SearchRequest();
        request.setQueryEmbedding(new double[]{1.0, 2.0, 3.0});
        request.setLimit(1);
        request.setDistanceMetric("cosine");
        request.setAlgorithm("brute-force");

        return request;
    }
}
