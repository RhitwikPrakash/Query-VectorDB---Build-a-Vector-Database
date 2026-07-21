package com.queryvectordb.session;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ClientWorkspaceStore {

    private static final Duration DEFAULT_TTL = Duration.ofHours(48);

    private final Map<String, ClientWorkspace> workspaces =
            new ConcurrentHashMap<>();
    private final long ttlMillis;
    private final Path dataDirectory;
    private final boolean persistenceEnabled;

    public ClientWorkspaceStore() {
        this(DEFAULT_TTL, null, false);
    }

    public ClientWorkspaceStore(Duration ttl) {
        this(ttl, null, false);
    }

    public ClientWorkspaceStore(Duration ttl, Path dataDirectory) {
        this(ttl, dataDirectory, true);
    }

    @Autowired
    public ClientWorkspaceStore(
            @Value("${app.client-data-ttl-hours:48}") long ttlHours,
            @Value("${app.client-data-directory:data/client-sessions}")
            String dataDirectory) {

        this(Duration.ofHours(ttlHours), Path.of(dataDirectory), true);
    }

    private ClientWorkspaceStore(
            Duration ttl,
            Path dataDirectory,
            boolean persistenceEnabled) {

        if (ttl == null || ttl.isZero() || ttl.isNegative()) {
            throw new IllegalArgumentException(
                    "Client data TTL must be greater than zero"
            );
        }

        this.ttlMillis = ttl.toMillis();
        this.dataDirectory = dataDirectory;
        this.persistenceEnabled = persistenceEnabled;

        if (persistenceEnabled) {
            createDataDirectory();
        }
    }

    public synchronized ClientWorkspace currentWorkspace() {
        String clientId = ClientSessionContext.getClientId();
        long now = System.currentTimeMillis();
        ClientWorkspace workspace = workspaces.get(clientId);

        if (workspace != null && workspace.isExpired(now)) {
            workspaces.remove(clientId);
            deleteWorkspaceFile(clientId);
            workspace = null;
        }

        if (workspace == null) {
            workspace = loadWorkspace(clientId, now);
            workspaces.put(clientId, workspace);
        }

        return workspace;
    }

    public synchronized void saveCurrentWorkspace() {
        if (!persistenceEnabled) {
            return;
        }

        String clientId = ClientSessionContext.getClientId();
        ClientWorkspace workspace = currentWorkspace();
        Path destination = workspaceFile(clientId);
        Path temporary = destination.resolveSibling(
                destination.getFileName() + ".tmp"
        );

        try (ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(temporary))) {

            output.writeObject(workspace.createSnapshot());
            output.flush();
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not persist client workspace",
                    exception
            );
        }

        try {
            try {
                Files.move(
                        temporary,
                        destination,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporary,
                        destination,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not persist client workspace",
                    exception
            );
        }
    }

    @Scheduled(fixedDelayString =
            "${app.client-data-cleanup-interval-ms:3600000}")
    public synchronized void removeExpiredWorkspaces() {
        long now = System.currentTimeMillis();

        workspaces.entrySet().removeIf(entry -> {
            if (!entry.getValue().isExpired(now)) {
                return false;
            }

            deleteWorkspaceFile(entry.getKey());
            return true;
        });

        if (!persistenceEnabled) {
            return;
        }

        try (var paths = Files.list(dataDirectory)) {
            paths.filter(path -> path.getFileName().toString().endsWith(".bin"))
                    .forEach(path -> removeExpiredFile(path, now));
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not clean expired client workspaces",
                    exception
            );
        }
    }

    private ClientWorkspace loadWorkspace(String clientId, long now) {
        if (!persistenceEnabled) {
            return new ClientWorkspace(now + ttlMillis);
        }

        Path file = workspaceFile(clientId);

        if (!Files.exists(file)) {
            return new ClientWorkspace(now + ttlMillis);
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(file))) {

            ClientWorkspaceSnapshot snapshot =
                    (ClientWorkspaceSnapshot) input.readObject();

            if (now >= snapshot.getExpiresAt()) {
                Files.deleteIfExists(file);
                return new ClientWorkspace(now + ttlMillis);
            }

            return ClientWorkspace.fromSnapshot(snapshot);
        } catch (IOException | ClassNotFoundException
                | ClassCastException exception) {

            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
            }

            return new ClientWorkspace(now + ttlMillis);
        }
    }

    private void removeExpiredFile(Path file, long now) {
        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(file))) {

            ClientWorkspaceSnapshot snapshot =
                    (ClientWorkspaceSnapshot) input.readObject();

            if (now >= snapshot.getExpiresAt()) {
                Files.deleteIfExists(file);
            }
        } catch (IOException | ClassNotFoundException
                | ClassCastException exception) {

            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
            }
        }
    }

    private void createDataDirectory() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not create the client data directory",
                    exception
            );
        }
    }

    private Path workspaceFile(String clientId) {
        return dataDirectory.resolve(clientId + ".bin");
    }

    private void deleteWorkspaceFile(String clientId) {
        if (!persistenceEnabled) {
            return;
        }

        try {
            Files.deleteIfExists(workspaceFile(clientId));
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not delete expired client workspace",
                    exception
            );
        }
    }
}
