package com.queryvectordb.session;

import com.queryvectordb.dto.InsertVectorRequest;
import com.queryvectordb.index.VectorIndexManager;
import com.queryvectordb.repository.VectorRepository;
import com.queryvectordb.service.VectorService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientWorkspaceIsolationTest {

    @TempDir
    Path temporaryDirectory;

    @AfterEach
    void clearClientContext() {
        ClientSessionContext.clear();
    }

    @Test
    void isolatesClientsAndRestoresTheirDataAfterRestart() {
        ClientWorkspaceStore firstStore = new ClientWorkspaceStore(
                Duration.ofHours(48),
                temporaryDirectory
        );
        VectorService firstService = createVectorService(firstStore);

        ClientSessionContext.setClientId("browser-client-a");
        firstService.insertVector(vector(7, "Client A vector"));

        ClientSessionContext.setClientId("browser-client-b");
        assertNull(firstService.getVector(7));
        firstService.insertVector(vector(7, "Client B vector"));

        ClientWorkspaceStore restartedStore = new ClientWorkspaceStore(
                Duration.ofHours(48),
                temporaryDirectory
        );
        VectorService restartedService = createVectorService(restartedStore);

        ClientSessionContext.setClientId("browser-client-a");
        assertEquals(
                "Client A vector",
                restartedService.getVector(7).getText()
        );

        ClientSessionContext.setClientId("browser-client-b");
        assertEquals(
                "Client B vector",
                restartedService.getVector(7).getText()
        );
    }

    @Test
    void expiresClientDataAfterConfiguredLifetime() throws Exception {
        ClientWorkspaceStore firstStore = new ClientWorkspaceStore(
                Duration.ofMillis(20),
                temporaryDirectory
        );
        VectorService firstService = createVectorService(firstStore);

        ClientSessionContext.setClientId("expiring-client");
        firstService.insertVector(vector(9, "Temporary vector"));

        Thread.sleep(35);

        ClientWorkspaceStore restartedStore = new ClientWorkspaceStore(
                Duration.ofMillis(20),
                temporaryDirectory
        );
        VectorService restartedService = createVectorService(restartedStore);

        assertNull(restartedService.getVector(9));
    }

    private VectorService createVectorService(ClientWorkspaceStore store) {
        return new VectorService(
                new VectorRepository(store),
                new VectorIndexManager(store)
        );
    }

    private InsertVectorRequest vector(int id, String text) {
        InsertVectorRequest request = new InsertVectorRequest();
        request.setId(id);
        request.setText(text);
        request.setCategory("test");
        request.setMetadata(new HashMap<>());
        request.setEmbedding(new double[]{1.0, 0.0, 0.0});
        return request;
    }
}
