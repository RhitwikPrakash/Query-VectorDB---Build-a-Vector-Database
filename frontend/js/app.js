import {api} from "./api.js?v=theme-20260721";

const DIMENSIONS = 16;
const THEME_STORAGE_KEY = "query-vector-db-background";
const COLORS = {
    cs: "#28d9ff",
    math: "#b58cff",
    food: "#ffb64d",
    sports: "#69f0ae",
    default: "#90a4ae"
};

const KEYWORDS = {
    cs: [
        "algorithm", "data", "tree", "graph", "array", "linked",
        "hash", "stack", "queue", "sort", "binary", "dynamic",
        "programming", "recursion", "complexity", "pointer", "node",
        "search", "insert", "bfs", "dfs", "heap", "trie"
    ],
    math: [
        "calculus", "matrix", "probability", "theorem", "integral",
        "derivative", "linear", "algebra", "equation", "function",
        "prime", "modular", "combinatorics", "permutation",
        "eigenvalue", "statistics", "proof"
    ],
    food: [
        "food", "pizza", "sushi", "ramen", "pasta", "recipe", "cook",
        "restaurant", "dish", "ingredient", "flavor", "spice", "noodle",
        "bread", "croissant", "taco", "fish", "rice", "soup"
    ],
    sports: [
        "sport", "basketball", "football", "tennis", "chess", "swim",
        "game", "score", "team", "athlete", "competition", "match",
        "tournament", "olympic", "dribble", "tackle", "serve"
    ]
};

function loadTheme() {
    try {
        return localStorage.getItem(THEME_STORAGE_KEY) === "white"
            ? "white"
            : "black";
    } catch (error) {
        return "black";
    }
}

function applyTheme(theme) {
    const selectedTheme = theme === "white" ? "white" : "black";
    document.documentElement.dataset.theme = selectedTheme;

    document.querySelectorAll(".theme-button").forEach((button) => {
        button.classList.toggle(
            "selected",
            button.dataset.theme === selectedTheme
        );
    });

    try {
        localStorage.setItem(THEME_STORAGE_KEY, selectedTheme);
    } catch (error) {
        // The selected theme still applies to the open page.
    }
}

applyTheme(loadTheme());

const DEMO_VECTORS = [
    demo(1001, "Linked List: nodes connected by pointers", "cs",
        [0.90, 0.85, 0.72, 0.68, 0.12, 0.08, 0.15, 0.10, 0.05, 0.08, 0.06, 0.09, 0.07, 0.11, 0.08, 0.06]),
    demo(1002, "Binary Search Tree: O(log n) search and insert", "cs",
        [0.88, 0.82, 0.78, 0.74, 0.15, 0.10, 0.08, 0.12, 0.06, 0.07, 0.08, 0.05, 0.09, 0.06, 0.07, 0.10]),
    demo(1003, "Dynamic Programming: memoization and overlapping subproblems", "cs",
        [0.82, 0.76, 0.88, 0.80, 0.20, 0.18, 0.12, 0.09, 0.07, 0.06, 0.08, 0.07, 0.08, 0.09, 0.06, 0.07]),
    demo(1004, "Graph BFS and DFS: breadth and depth first traversal", "cs",
        [0.85, 0.80, 0.75, 0.82, 0.18, 0.14, 0.10, 0.08, 0.06, 0.09, 0.07, 0.06, 0.10, 0.08, 0.09, 0.07]),
    demo(1005, "Hash Table: O(1) lookup with collision chaining", "cs",
        [0.87, 0.78, 0.70, 0.76, 0.13, 0.11, 0.09, 0.14, 0.08, 0.07, 0.06, 0.08, 0.07, 0.10, 0.08, 0.09]),
    demo(1006, "Calculus: derivatives, integrals, and limits", "math",
        [0.12, 0.15, 0.18, 0.10, 0.91, 0.86, 0.78, 0.72, 0.08, 0.06, 0.07, 0.09, 0.07, 0.08, 0.06, 0.10]),
    demo(1007, "Linear Algebra: matrices, eigenvalues, and eigenvectors", "math",
        [0.20, 0.18, 0.15, 0.12, 0.88, 0.90, 0.82, 0.76, 0.09, 0.07, 0.08, 0.06, 0.10, 0.07, 0.08, 0.09]),
    demo(1008, "Probability: distributions, random variables, and Bayes theorem", "math",
        [0.15, 0.12, 0.20, 0.18, 0.84, 0.80, 0.88, 0.82, 0.07, 0.08, 0.06, 0.10, 0.09, 0.06, 0.09, 0.08]),
    demo(1009, "Number Theory: primes, modular arithmetic, and RSA", "math",
        [0.22, 0.16, 0.14, 0.20, 0.80, 0.85, 0.76, 0.90, 0.08, 0.09, 0.07, 0.06, 0.08, 0.10, 0.07, 0.06]),
    demo(1010, "Combinatorics: permutations and combinations", "math",
        [0.18, 0.20, 0.16, 0.14, 0.86, 0.78, 0.84, 0.80, 0.06, 0.07, 0.09, 0.08, 0.06, 0.09, 0.10, 0.07]),
    demo(1011, "Neapolitan Pizza: wood-fired dough and tomatoes", "food",
        [0.08, 0.06, 0.09, 0.07, 0.07, 0.08, 0.06, 0.09, 0.90, 0.86, 0.78, 0.72, 0.08, 0.06, 0.09, 0.07]),
    demo(1012, "Sushi: vinegared rice, raw fish, and nori rolls", "food",
        [0.06, 0.08, 0.07, 0.09, 0.09, 0.06, 0.08, 0.07, 0.86, 0.90, 0.82, 0.76, 0.07, 0.09, 0.06, 0.08]),
    demo(1013, "Ramen: noodle soup with chashu and soft-boiled eggs", "food",
        [0.09, 0.07, 0.06, 0.08, 0.08, 0.09, 0.07, 0.06, 0.82, 0.78, 0.90, 0.84, 0.09, 0.07, 0.08, 0.06]),
    demo(1014, "Tacos: corn tortillas with carnitas and salsa", "food",
        [0.07, 0.09, 0.08, 0.06, 0.06, 0.07, 0.09, 0.08, 0.78, 0.82, 0.86, 0.90, 0.06, 0.08, 0.07, 0.09]),
    demo(1015, "Croissant: buttery pastry with flaky layers", "food",
        [0.06, 0.07, 0.10, 0.09, 0.10, 0.06, 0.07, 0.10, 0.85, 0.80, 0.76, 0.82, 0.09, 0.07, 0.10, 0.06]),
    demo(1016, "Basketball: shooting, dribbling, and slam dunks", "sports",
        [0.09, 0.07, 0.08, 0.10, 0.08, 0.09, 0.07, 0.06, 0.08, 0.07, 0.09, 0.06, 0.91, 0.85, 0.78, 0.72]),
    demo(1017, "Football: tackles, touchdowns, and field goals", "sports",
        [0.07, 0.09, 0.06, 0.08, 0.09, 0.07, 0.10, 0.08, 0.07, 0.09, 0.08, 0.07, 0.87, 0.89, 0.82, 0.76]),
    demo(1018, "Tennis: volleys, groundstrokes, and Wimbledon serves", "sports",
        [0.08, 0.06, 0.09, 0.07, 0.07, 0.08, 0.06, 0.09, 0.09, 0.06, 0.07, 0.08, 0.83, 0.80, 0.88, 0.82]),
    demo(1019, "Chess: openings, endgames, tactics, and strategy", "sports",
        [0.25, 0.20, 0.22, 0.18, 0.22, 0.18, 0.20, 0.15, 0.06, 0.08, 0.07, 0.09, 0.80, 0.84, 0.78, 0.90]),
    demo(1020, "Swimming: butterfly, freestyle, and Olympic competition", "sports",
        [0.06, 0.08, 0.07, 0.09, 0.08, 0.06, 0.09, 0.07, 0.10, 0.08, 0.06, 0.07, 0.85, 0.82, 0.86, 0.80])
];

const canvas = document.getElementById("vector-canvas");
const context = canvas.getContext("2d");
const tooltip = document.getElementById("point-tooltip");

let selectedAlgorithm = "hnsw";
let vectors = [];
let projectedPoints = [];
let bounds = {minX: -1, maxX: 1, minY: -1, maxY: 1};
let hitIds = new Set();
let queryPoint = null;
let hoveredPoint = null;
let pulse = 0;
let toastTimer;

function demo(id, text, category, embedding) {
    return {
        id,
        text,
        category,
        metadata: {source: "built-in demo"},
        embedding
    };
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.classList.toggle("error", isError);
    toast.classList.add("visible");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove("visible"), 3500);
}

async function withBusy(button, workingText, action) {
    const originalText = button.textContent;
    button.disabled = true;
    button.textContent = workingText;

    try {
        await action();
    } catch (error) {
        showToast(error.message, true);
    } finally {
        button.disabled = false;
        button.textContent = originalText;
    }
}

function hashText(text) {
    let value = 2166136261;

    for (const character of text) {
        value ^= character.charCodeAt(0);
        value = Math.imul(value, 16777619);
    }

    return Math.abs(value);
}

function textToEmbedding(text) {
    const words = text.toLowerCase().split(/\s+/);
    const scores = {cs: 0, math: 0, food: 0, sports: 0};

    for (const word of words) {
        for (const [category, keywords] of Object.entries(KEYWORDS)) {
            if (keywords.some((keyword) =>
                word.includes(keyword) || keyword.startsWith(word))) {

                scores[category] += 0.35;
            }
        }
    }

    const maximum = Math.max(...Object.values(scores), 0.01);
    const embedding = new Array(DIMENSIONS).fill(0.08);
    const seed = hashText(text);
    const groups = {cs: 0, math: 4, food: 8, sports: 12};

    for (const [category, start] of Object.entries(groups)) {
        if (scores[category] === 0) {
            continue;
        }

        const base = Math.min((scores[category] / maximum) * 0.88, 0.94);

        for (let offset = 0; offset < 4; offset++) {
            const jitter = (((seed >> (offset * 3)) & 7) - 3) * 0.006;
            const multiplier = 1 - offset * 0.045;
            embedding[start + offset] = Math.max(
                0.05,
                base * multiplier + jitter
            );
        }
    }

    if (Object.values(scores).every((score) => score === 0)) {
        for (let index = 0; index < DIMENSIONS; index++) {
            embedding[index] = 0.08 + ((seed >> (index % 16)) & 7) * 0.012;
        }
    }

    return embedding;
}

function pca2D(embeddings) {
    if (embeddings.length < 2) {
        return embeddings.map(() => [0, 0]);
    }

    const dimensions = embeddings[0].length;
    const mean = new Array(dimensions).fill(0);

    for (const embedding of embeddings) {
        for (let index = 0; index < dimensions; index++) {
            mean[index] += embedding[index] / embeddings.length;
        }
    }

    const centered = embeddings.map((embedding) =>
        embedding.map((value, index) => value - mean[index])
    );

    function powerIteration(excludedVector) {
        let vector = new Array(dimensions)
            .fill(0)
            .map((value, index) => 1 / (index + 2));

        for (let iteration = 0; iteration < 120; iteration++) {
            const projected = centered.map((row) =>
                row.reduce((sum, value, index) =>
                    sum + value * vector[index], 0)
            );
            const next = new Array(dimensions).fill(0);

            for (let row = 0; row < centered.length; row++) {
                for (let column = 0; column < dimensions; column++) {
                    next[column] += centered[row][column] * projected[row];
                }
            }

            if (excludedVector) {
                const dot = next.reduce((sum, value, index) =>
                    sum + value * excludedVector[index], 0);

                for (let index = 0; index < dimensions; index++) {
                    next[index] -= dot * excludedVector[index];
                }
            }

            const length = Math.sqrt(
                next.reduce((sum, value) => sum + value * value, 0)
            );

            if (length < 1e-10) {
                break;
            }

            vector = next.map((value) => value / length);
        }

        return vector;
    }

    const firstComponent = powerIteration(null);
    const secondComponent = powerIteration(firstComponent);

    return centered.map((row) => [
        row.reduce((sum, value, index) =>
            sum + value * firstComponent[index], 0),
        row.reduce((sum, value, index) =>
            sum + value * secondComponent[index], 0)
    ]);
}

function updateProjection() {
    if (vectors.length === 0) {
        projectedPoints = [];
        return;
    }

    const coordinates = pca2D(vectors.map((vector) => vector.embedding));
    projectedPoints = vectors.map((item, index) => ({
        x: coordinates[index][0],
        y: coordinates[index][1],
        item
    }));

    const xValues = projectedPoints.map((point) => point.x);
    const yValues = projectedPoints.map((point) => point.y);
    const minX = Math.min(...xValues);
    const maxX = Math.max(...xValues);
    const minY = Math.min(...yValues);
    const maxY = Math.max(...yValues);
    const paddingX = (maxX - minX) * 0.2 || 0.5;
    const paddingY = (maxY - minY) * 0.2 || 0.5;

    bounds = {
        minX: minX - paddingX,
        maxX: maxX + paddingX,
        minY: minY - paddingY,
        maxY: maxY + paddingY
    };
}

function resizeCanvas() {
    const rectangle = canvas.parentElement.getBoundingClientRect();
    const ratio = window.devicePixelRatio || 1;
    canvas.width = Math.max(1, Math.floor(rectangle.width * ratio));
    canvas.height = Math.max(1, Math.floor(rectangle.height * ratio));
    context.setTransform(ratio, 0, 0, ratio, 0, 0);
}

function worldToCanvas(x, y) {
    const width = canvas.clientWidth;
    const height = canvas.clientHeight;
    const padding = Math.min(74, Math.max(42, width * 0.08));
    const rangeX = bounds.maxX - bounds.minX || 1;
    const rangeY = bounds.maxY - bounds.minY || 1;

    return [
        padding + ((x - bounds.minX) / rangeX) * (width - 2 * padding),
        height - padding
            - ((y - bounds.minY) / rangeY) * (height - 2 * padding)
    ];
}

function drawCanvas() {
    const width = canvas.clientWidth;
    const height = canvas.clientHeight;
    context.clearRect(0, 0, width, height);
    const whiteTheme = document.documentElement.dataset.theme === "white";
    context.fillStyle = whiteTheme ? "#f5f2e9" : "#07070f";
    context.fillRect(0, 0, width, height);

    context.strokeStyle = whiteTheme ? "#ded7ca" : "#101020";
    context.lineWidth = 1;

    for (let step = 0; step <= 8; step++) {
        const x = 65 + (step / 8) * (width - 130);
        const y = 65 + (step / 8) * (height - 130);
        context.beginPath();
        context.moveTo(x, 65);
        context.lineTo(x, height - 65);
        context.stroke();
        context.beginPath();
        context.moveTo(65, y);
        context.lineTo(width - 65, y);
        context.stroke();
    }

    if (queryPoint && hitIds.size > 0) {
        const [queryX, queryY] = worldToCanvas(queryPoint.x, queryPoint.y);

        for (const point of projectedPoints) {
            if (!hitIds.has(point.item.id)) {
                continue;
            }

            const [pointX, pointY] = worldToCanvas(point.x, point.y);
            context.setLineDash([4, 5]);
            context.strokeStyle = "rgba(113, 103, 255, 0.28)";
            context.beginPath();
            context.moveTo(queryX, queryY);
            context.lineTo(pointX, pointY);
            context.stroke();
            context.setLineDash([]);
        }
    }

    for (const point of projectedPoints) {
        const [x, y] = worldToCanvas(point.x, point.y);
        const color = COLORS[point.item.category] || COLORS.default;
        const isHit = hitIds.has(point.item.id);
        const isHovered = hoveredPoint?.item.id === point.item.id;
        const radius = isHit ? 11 : 8;
        const glow = context.createRadialGradient(x, y, 0, x, y, radius * 4);
        glow.addColorStop(0, `${color}${isHit ? "bb" : "88"}`);
        glow.addColorStop(1, "transparent");
        context.fillStyle = glow;
        context.beginPath();
        context.arc(x, y, radius * 4, 0, Math.PI * 2);
        context.fill();

        if (isHit) {
            context.strokeStyle = `${color}66`;
            context.lineWidth = 1.5;
            context.beginPath();
            context.arc(
                x,
                y,
                radius + 6 + Math.sin(pulse) * 2.5,
                0,
                Math.PI * 2
            );
            context.stroke();
        }

        context.fillStyle = color;
        context.beginPath();
        context.arc(x, y, radius, 0, Math.PI * 2);
        context.fill();

        if (isHovered) {
            context.strokeStyle = color;
            context.lineWidth = 1.5;
            context.beginPath();
            context.arc(x, y, radius + 5, 0, Math.PI * 2);
            context.stroke();
        }
    }

    if (queryPoint) {
        const [x, y] = worldToCanvas(queryPoint.x, queryPoint.y);
        context.save();
        context.translate(x, y);
        context.shadowColor = "white";
        context.shadowBlur = 18;
        context.fillStyle = "white";
        context.beginPath();

        for (let index = 0; index < 10; index++) {
            const angle = index * Math.PI / 5 - Math.PI / 2;
            const radius = index % 2 === 0 ? 15 : 6;
            const starX = Math.cos(angle) * radius;
            const starY = Math.sin(angle) * radius;

            if (index === 0) {
                context.moveTo(starX, starY);
            } else {
                context.lineTo(starX, starY);
            }
        }

        context.closePath();
        context.fill();
        context.restore();
    }

    pulse += 0.055;
    requestAnimationFrame(drawCanvas);
}

async function seedAndLoadVectors() {
    vectors = await api.getVectors();

    if (vectors.length === 0) {
        await api.insertVectorBatch(DEMO_VECTORS);
        vectors = await api.getVectors();
    }

    const dimensions = vectors[0]?.embedding?.length || 0;
    document.getElementById("database-stats").textContent =
        `${vectors.length} vectors · ${dimensions} dimensions`;
    updateProjection();
    await loadHnswInfo();
}

async function loadStatus() {
    const status = await api.getStatus();
    const badge = document.getElementById("ollama-badge");
    const card = document.getElementById("ollama-card");

    if (status.ollamaAvailable) {
        badge.textContent = "GEMINI ✓";
        badge.className = "badge status-badge online";
        card.className = "ollama-card online";
        card.innerHTML = `<strong>● Online</strong><br>Embedding: ${status.embeddingModel}<br>Generation: ${status.languageModel}`;
    } else {
        badge.textContent = "GEMINI ✕";
        badge.className = "badge status-badge offline";
        card.className = "ollama-card";
        card.textContent = "Gemini API is not configured. Document and Ask AI features need GEMINI_API_KEY.";
    }
}

async function loadHnswInfo() {
    const info = await api.getHnswInfo();
    const entries = Object.entries(info.connectionsByLayer || {});
    const maximum = Math.max(...entries.map((entry) => entry[1]), 1);
    document.getElementById("hnsw-summary").textContent =
        `${info.nodeCount} nodes · ${Math.max(info.highestLevel + 1, 0)} layers`;

    const container = document.getElementById("hnsw-layers");
    container.replaceChildren();

    for (const [level, connections] of entries.reverse()) {
        const row = document.createElement("div");
        row.className = "layer-row";
        row.innerHTML = `<strong>L${level}</strong><div class="layer-track"><div class="layer-fill" style="width:${Math.max(connections / maximum * 100, 4)}%"></div></div><span>${connections} edges</span>`;
        container.append(row);
    }
}

function enforceMetricForAlgorithm(showMessage = true) {
    const select = document.getElementById("distance-select");

    if (selectedAlgorithm === "hnsw" && select.value !== "cosine") {
        select.value = "cosine";
        if (showMessage) {
            showToast("HNSW uses cosine distance in this implementation");
        }
    }

    if (selectedAlgorithm === "kd-tree" && select.value !== "euclidean") {
        select.value = "euclidean";
        if (showMessage) {
            showToast("KD-tree uses Euclidean distance in this implementation");
        }
    }
}

async function runSearch() {
    const query = document.getElementById("query-input").value.trim();

    if (!query) {
        showToast("Enter a concept to search", true);
        return;
    }

    enforceMetricForAlgorithm(false);
    const distanceMetric = document.getElementById("distance-select").value;
    const limit = Number(document.getElementById("top-k").value);
    const response = await api.searchVectors({
        queryEmbedding: textToEmbedding(query),
        limit,
        distanceMetric,
        algorithm: selectedAlgorithm
    });

    hitIds = new Set(response.results.map((result) => result.item.id));
    const matchingPoints = response.results
        .map((result) => projectedPoints.find((point) =>
            point.item.id === result.item.id))
        .filter(Boolean);

    if (matchingPoints.length > 0) {
        let weightedX = 0;
        let weightedY = 0;
        let totalWeight = 0;

        matchingPoints.slice(0, 3).forEach((point, index) => {
            const weight = 1 / (index + 1);
            weightedX += point.x * weight;
            weightedY += point.y * weight;
            totalWeight += weight;
        });

        queryPoint = {
            x: weightedX / totalWeight,
            y: weightedY / totalWeight
        };
    }

    renderSearchResults(response.results);
    const nanoseconds = response.searchTimeNanoseconds;
    document.getElementById("latency-value").textContent =
        nanoseconds < 1_000_000
            ? `${(nanoseconds / 1_000).toFixed(2)} μs`
            : `${(nanoseconds / 1_000_000).toFixed(2)} ms`;
    document.getElementById("latency-note").textContent =
        `${selectedAlgorithm.toUpperCase()} · ${distanceMetric} · k=${limit}`;
}

function renderSearchResults(results) {
    const container = document.getElementById("search-results");
    container.className = "result-list";
    container.replaceChildren();

    if (results.length === 0) {
        container.className = "empty-state";
        container.textContent = "No nearest vectors found.";
        return;
    }

    results.forEach((result, index) => {
        const card = document.createElement("article");
        const color = COLORS[result.item.category] || COLORS.default;
        card.className = "result-card";

        const rank = document.createElement("div");
        rank.className = "result-rank";
        rank.textContent = `#${index + 1} nearest`;

        const text = document.createElement("div");
        text.className = "result-text";
        text.textContent = result.item.text;

        const footer = document.createElement("div");
        footer.className = "result-footer";

        const category = document.createElement("span");
        category.className = "category-chip";
        category.style.color = color;
        category.textContent = result.item.category;

        const distance = document.createElement("span");
        distance.className = "distance-value";
        distance.textContent = `distance ${result.distance.toFixed(5)}`;

        footer.append(category, distance);
        card.append(rank, text, footer);
        container.append(card);
    });
}

async function compareAlgorithms() {
    const query = document.getElementById("query-input").value.trim()
        || "binary tree algorithm";
    const results = await api.runBenchmark({
        queryEmbedding: textToEmbedding(query),
        limit: Number(document.getElementById("top-k").value),
        distanceMetric: document.getElementById("distance-select").value
    });
    const supportedResults = results.filter((result) => result.supported);
    const maximum = Math.max(
        ...supportedResults.map((result) => result.searchTimeNanoseconds),
        1
    );
    const container = document.getElementById("benchmark-bars");
    container.replaceChildren();

    for (const result of results) {
        const row = document.createElement("div");
        row.className = "benchmark-row";
        const time = result.supported
            ? `${(result.searchTimeNanoseconds / 1_000).toFixed(2)} μs`
            : "not supported";
        const width = result.supported
            ? Math.max(result.searchTimeNanoseconds / maximum * 100, 3)
            : 0;
        const color = result.algorithm === "hnsw"
            ? COLORS.math
            : result.algorithm === "kd-tree"
                ? COLORS.cs
                : COLORS.sports;

        row.innerHTML = `<div class="benchmark-label"><span>${result.algorithm}</span><span>${time}</span></div><div class="benchmark-track"><div class="benchmark-fill" style="width:${width}%;background:${color}"></div></div>`;
        container.append(row);
    }
}

async function loadDocuments() {
    const documents = await api.getDocuments();
    const container = document.getElementById("document-list");
    document.getElementById("document-count").textContent = documents.length;
    container.replaceChildren();

    if (documents.length === 0) {
        container.innerHTML = "<div class=\"empty-state\">No documents inserted yet.</div>";
        return;
    }

    for (const documentChunk of documents) {
        const card = document.createElement("article");
        card.className = "document-card";

        const title = document.createElement("div");
        title.className = "document-title";
        title.textContent = `${documentChunk.documentTitle} · chunk ${documentChunk.chunkIndex + 1}`;

        const preview = document.createElement("div");
        preview.className = "document-preview";
        preview.textContent = documentChunk.text.length > 115
            ? `${documentChunk.text.slice(0, 115)}...`
            : documentChunk.text;

        const footer = document.createElement("div");
        footer.className = "document-footer";
        const dimensions = document.createElement("span");
        dimensions.className = "distance-value";
        dimensions.textContent = `${documentChunk.embedding.length} dimensions`;

        const deleteButton = document.createElement("button");
        deleteButton.className = "delete-button";
        deleteButton.textContent = "Delete";
        deleteButton.addEventListener("click", () => {
            withBusy(deleteButton, "...", async () => {
                await api.deleteDocument(documentChunk.id);
                await loadDocuments();
            });
        });

        footer.append(dimensions, deleteButton);
        card.append(title, preview, footer);
        container.append(card);
    }
}

async function insertDocument() {
    const title = document.getElementById("document-title").value.trim();
    const text = document.getElementById("document-text").value.trim();

    if (!title || !text) {
        showToast("Enter both a document title and text", true);
        return;
    }

    const chunks = await api.insertDocument({title, text});
    document.getElementById("document-title").value = "";
    document.getElementById("document-text").value = "";
    document.getElementById("document-status").textContent =
        `Inserted ${chunks.length} embedded chunk(s).`;
    await Promise.all([loadDocuments(), loadStatus()]);
}

async function askQuestion() {
    const question = document.getElementById("question-input").value.trim();

    if (!question) {
        showToast("Enter a question", true);
        return;
    }

    const documents = await api.getDocuments();

    if (documents.length === 0) {
        showToast("Insert a document before using Ask AI", true);
        switchTab("documents");
        return;
    }

    const conversation = document.getElementById("conversation");
    conversation.replaceChildren();

    const questionBubble = document.createElement("div");
    questionBubble.className = "question-bubble";
    questionBubble.textContent = question;

    const thinking = document.createElement("div");
    thinking.className = "thinking";
    thinking.innerHTML = "<span class=\"spinner\"></span>Retrieving context and generating...";
    conversation.append(questionBubble, thinking);

    const response = await api.askQuestion({
        question,
        limit: Number(document.getElementById("question-limit").value)
    });
    thinking.remove();

    const answer = document.createElement("div");
    answer.className = "answer-bubble";
    const label = document.createElement("div");
    label.className = "answer-label";
    label.textContent = "🤖 LOCAL ANSWER";
    const answerText = document.createElement("div");
    answerText.textContent = response.answer;
    const contextRow = document.createElement("div");
    contextRow.className = "context-row";

    response.sources.forEach((source, index) => {
        const chip = document.createElement("span");
        chip.className = "context-chip";
        chip.textContent = `Context ${index + 1} · ${source.distance.toFixed(3)}`;
        contextRow.append(chip);
    });

    answer.append(label, answerText, contextRow);
    conversation.append(answer);
    document.getElementById("question-input").value = "";
}

function switchTab(tabName) {
    document.querySelectorAll(".tab").forEach((tab) => {
        tab.classList.toggle("selected", tab.dataset.tab === tabName);
    });
    document.querySelectorAll(".tab-panel").forEach((panel) => {
        panel.classList.toggle("selected", panel.id === `tab-${tabName}`);
    });

    if (tabName === "documents") {
        loadDocuments().catch((error) => showToast(error.message, true));
    }
}

document.querySelectorAll(".algorithm-button").forEach((button) => {
    button.addEventListener("click", () => {
        document.querySelectorAll(".algorithm-button").forEach((item) =>
            item.classList.remove("selected"));
        button.classList.add("selected");
        selectedAlgorithm = button.dataset.algorithm;
        enforceMetricForAlgorithm();
    });
});

document.querySelectorAll(".tab").forEach((tab) => {
    tab.addEventListener("click", () => switchTab(tab.dataset.tab));
});

document.querySelectorAll(".theme-button").forEach((button) => {
    button.addEventListener("click", () => {
        applyTheme(button.dataset.theme);
    });
});

document.getElementById("top-k").addEventListener("input", (event) => {
    document.getElementById("top-k-value").textContent = event.target.value;
});

document.getElementById("distance-select").addEventListener("change", () => {
    enforceMetricForAlgorithm();
});

document.getElementById("query-input").addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
        document.getElementById("search-button").click();
    }
});

document.getElementById("question-input").addEventListener("keydown", (event) => {
    if (event.key === "Enter" && event.ctrlKey) {
        document.getElementById("ask-button").click();
    }
});

document.getElementById("search-button").addEventListener("click", (event) => {
    withBusy(event.currentTarget, "Searching...", runSearch);
});

document.getElementById("compare-button").addEventListener("click", (event) => {
    withBusy(event.currentTarget, "Comparing...", compareAlgorithms);
});

document.getElementById("document-button").addEventListener("click", (event) => {
    withBusy(event.currentTarget, "Embedding...", insertDocument);
});

document.getElementById("ask-button").addEventListener("click", (event) => {
    withBusy(event.currentTarget, "Thinking...", askQuestion);
});

canvas.addEventListener("mousemove", (event) => {
    const rectangle = canvas.getBoundingClientRect();
    const mouseX = event.clientX - rectangle.left;
    const mouseY = event.clientY - rectangle.top;
    hoveredPoint = null;
    let nearestDistance = 18;

    for (const point of projectedPoints) {
        const [x, y] = worldToCanvas(point.x, point.y);
        const distance = Math.hypot(mouseX - x, mouseY - y);

        if (distance < nearestDistance) {
            nearestDistance = distance;
            hoveredPoint = point;
        }
    }

    if (hoveredPoint) {
        const color = COLORS[hoveredPoint.item.category] || COLORS.default;
        tooltip.style.display = "block";
        tooltip.style.left = `${event.clientX + 14}px`;
        tooltip.style.top = `${event.clientY - 8}px`;
        tooltip.innerHTML = `<span style="color:${color}">[${hoveredPoint.item.category.toUpperCase()}]</span><br>${hoveredPoint.item.text}`;
    } else {
        tooltip.style.display = "none";
    }
});

canvas.addEventListener("mouseleave", () => {
    hoveredPoint = null;
    tooltip.style.display = "none";
});

window.addEventListener("resize", resizeCanvas);
resizeCanvas();
drawCanvas();

Promise.all([
    seedAndLoadVectors(),
    loadStatus(),
    loadDocuments()
]).catch((error) => showToast(error.message, true));

