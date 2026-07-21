const API_BASE = globalThis.QUERY_VECTOR_DB_API_BASE || "/api";
const CLIENT_SESSION_KEY = "query-vector-db-client-session";
const CLIENT_SESSION_DURATION = 48 * 60 * 60 * 1000;

function createClientId() {
    if (globalThis.crypto?.randomUUID) {
        return globalThis.crypto.randomUUID();
    }

    return `client-${Date.now()}-${Math.random().toString(36).slice(2)}`;
}

function loadClientSession() {
    const now = Date.now();

    try {
        const saved = JSON.parse(
            localStorage.getItem(CLIENT_SESSION_KEY) || "null"
        );

        if (saved?.id && saved.expiresAt > now) {
            return saved;
        }
    } catch (error) {
        localStorage.removeItem(CLIENT_SESSION_KEY);
    }

    const session = {
        id: createClientId(),
        expiresAt: now + CLIENT_SESSION_DURATION
    };

    try {
        localStorage.setItem(CLIENT_SESSION_KEY, JSON.stringify(session));
    } catch (error) {
        // Private browsing may disable storage. The in-memory ID still isolates
        // this open page from other users.
    }

    return session;
}

const clientSession = loadClientSession();

async function request(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
        headers: {
            "Content-Type": "application/json",
            "X-Client-Id": clientSession.id,
            ...options.headers
        },
        ...options
    });

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        const message = typeof body === "object" && body.message
            ? body.message
            : `Request failed with status ${response.status}`;

        throw new Error(message);
    }

    return body;
}

export const api = {
    getStatus() {
        return request("/status");
    },

    getVectors() {
        return request("/vectors");
    },

    insertVector(vector) {
        return request("/vectors", {
            method: "POST",
            body: JSON.stringify(vector)
        });
    },

    insertVectorBatch(vectors) {
        return request("/vectors/batch", {
            method: "POST",
            body: JSON.stringify({vectors})
        });
    },

    deleteVector(id) {
        return request(`/vectors/${id}`, {method: "DELETE"});
    },

    searchVectors(searchRequest) {
        return request("/vectors/search", {
            method: "POST",
            body: JSON.stringify(searchRequest)
        });
    },

    getIndexStats() {
        return request("/index/stats");
    },

    getHnswInfo() {
        return request("/index/hnsw");
    },

    insertDocument(document) {
        return request("/documents", {
            method: "POST",
            body: JSON.stringify(document)
        });
    },

    getDocuments() {
        return request("/documents");
    },

    deleteDocument(id) {
        return request(`/documents/${id}`, {method: "DELETE"});
    },

    askQuestion(question) {
        return request("/rag/ask", {
            method: "POST",
            body: JSON.stringify(question)
        });
    },

    runBenchmark(benchmarkRequest) {
        return request("/benchmark", {
            method: "POST",
            body: JSON.stringify(benchmarkRequest)
        });
    },

    exportSnapshot() {
        return request("/snapshots");
    },

    importSnapshot(snapshot) {
        return request("/snapshots/import", {
            method: "POST",
            body: JSON.stringify(snapshot)
        });
    }
};
