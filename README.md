# Query VectorDB

Query VectorDB is an educational vector database and local RAG application
built from scratch with Java 21 and Spring Boot. It includes brute-force,
KD-tree, and HNSW search implementations.

## Features

- Insert, list, search, and delete vectors.
- Search with cosine, Euclidean, or Manhattan distance.
- Compare brute-force, KD-tree, and HNSW search.
- Insert several vectors in one request.
- Export and import vector snapshots.
- Split documents into overlapping chunks.
- Create embeddings and grounded answers with Ollama.
- Benchmark the three search algorithms.
- Inspect application and index statistics.
- Keep every browser's vectors and documents in an isolated workspace.
- Expire and delete each workspace automatically after 48 hours.
- Let each user choose a persistent Black or White interface background.

## Requirements

- Java 21
- Maven 3.9 or newer
- Ollama
- The `nomic-embed-text` and `llama3.2:3b` Ollama models

## One-time setup

Run these PowerShell commands:

```powershell
ollama pull nomic-embed-text
ollama pull llama3.2:3b
```

Check the installed tools:

```powershell
java -version
javac -version
mvn -version
ollama --version
```

## Run the application

Open PowerShell in the project folder and run:

```powershell
mvn clean test
mvn spring-boot:run
```

The API starts at `http://localhost:8081`.

Check its status:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/api/status"
```

## Search rules

- `brute-force` supports `cosine`, `euclidean`, and `manhattan`.
- `kd-tree` currently uses `euclidean`.
- `hnsw` currently uses `cosine`.

## Main API routes

| Method | Route | Purpose |
|---|---|---|
| POST | `/api/vectors` | Insert one vector |
| GET | `/api/vectors` | List vectors |
| POST | `/api/vectors/search` | Search vectors |
| POST | `/api/vectors/batch` | Insert a vector batch |
| GET | `/api/index/stats` | Show index sizes |
| GET | `/api/index/hnsw` | Show HNSW graph information |
| POST | `/api/documents` | Chunk and embed a document |
| POST | `/api/rag/ask` | Ask a grounded question |
| POST | `/api/benchmark` | Compare search algorithms |
| GET | `/api/snapshots` | Export vectors |
| POST | `/api/snapshots/import` | Import vectors |

Ready-to-run request examples are available in `api-requests.http`.

## Browser dashboard

The browser frontend is kept separately in the `frontend` folder. In the
Docker deployment, Nginx serves it and forwards `/api` requests to Spring
Boot. The browser creates a random anonymous client ID and sends it in the
`X-Client-Id` header. This keeps data from different browsers and computers
separate without collecting a name, email address, or account.

Each client ID and its server-side workspace expire after 48 hours. The
Docker `client_data` volume preserves unexpired workspaces if the backend
container restarts.

## Run the deployable demo with Docker

Create the local environment file:

```powershell
Copy-Item .env.example .env
```

Build and start the complete application:

```powershell
docker compose up --build
```

Open `http://localhost:3000` to use the dashboard. The first startup can take
longer because Docker downloads the images and Ollama models.

Stop the application with:

```powershell
docker compose down
```

The Ollama models remain in the `ollama_data` Docker volume, and temporary
client workspaces remain in the `client_data` volume. Add `-v` to the down
command only when you intentionally want to remove both.

For a quick local preview that uses Ollama already running on Windows, set
`OLLAMA_BASE_URL=http://host.docker.internal:11434` before starting only the
backend and frontend containers.

## Streamlit Community Cloud frontend

The separate Python frontend starts from `streamlit_app.py`. It reuses the
same dashboard and calls a Java/Ollama backend at a public HTTPS address.

In Streamlit Community Cloud, use these settings:

- Repository: `RhitwikPrakash/Query-VectorDB---Build-a-Vector-Database`
- Branch: `main`
- Main file path: `streamlit_app.py`

Add this secret in the Streamlit app settings:

```toml
BACKEND_URL = "https://your-public-backend.example.com"
```

The value must be the public origin only, without `/api` at the end. The
included example points to a temporary Cloudflare Quick Tunnel for testing.
That address works only while the local PC, Docker services, and tunnel are
running. Replace it with the URL of an always-on Docker host for a permanent
deployment.

To preview the Streamlit frontend locally:

```powershell
python -m pip install -r requirements.txt
$env:QUERY_VECTOR_DB_BACKEND_URL = "https://your-public-backend.example.com"
python -m streamlit run streamlit_app.py
```

Streamlit Community Cloud hosts only the Python frontend. The Spring Boot,
Nginx, and Ollama services remain on the separate Docker-capable backend host.

When calling the API outside the included frontend, send a stable unique
`X-Client-Id` header. Requests without that header use the shared
`default-client` workspace and should be limited to local testing.
