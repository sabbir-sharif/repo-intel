
const API_BASE_URL = "/api/v1/analyses";

const elements = {
    form: document.getElementById("analysisForm"),
    repositoryUrl: document.getElementById("repositoryUrl"),
    analyzeButton: document.getElementById("analyzeButton"),
    buttonText: document.getElementById("buttonText"),
    buttonIcon: document.getElementById("buttonIcon"),
    message: document.getElementById("analysisMessage"),

    emptyState: document.getElementById("emptyState"),
    reportSection: document.getElementById("reportSection"),

    apiStatusDot: document.getElementById("apiStatusDot"),
    apiStatusText: document.getElementById("apiStatusText")
};

const state = {
    analysisId: null,
    javaFiles: [],
    currentPage: 1,
    pageSize: 8
};


/* =========================================
   INITIALIZATION
========================================= */

document.addEventListener("DOMContentLoaded", () => {

    checkApiConnection();

    elements.form.addEventListener("submit", handleAnalysisSubmit);

    document.getElementById("previousPage")
        .addEventListener("click", () => changePage(-1));

    document.getElementById("nextPage")
        .addEventListener("click", () => changePage(1));

});


/* =========================================
   API CONNECTION
========================================= */

async function checkApiConnection() {

    try {

        const response = await fetch("/", {
            method: "GET"
        });

        if (response.ok) {
            elements.apiStatusDot.style.background = "#34d399";
            elements.apiStatusText.textContent = "API Connected";
        } else {
            throw new Error("Server unavailable");
        }

    } catch (error) {

        elements.apiStatusDot.style.background = "#f87171";
        elements.apiStatusText.textContent = "API Unavailable";

    }
}

/* =========================================
   SUBMIT ANALYSIS
========================================= */

async function handleAnalysisSubmit(event) {

    event.preventDefault();

    const repositoryUrl = elements.repositoryUrl.value.trim();

    if (!repositoryUrl) {
        showMessage("Please enter a GitHub repository URL.", "error");
        return;
    }

    if (!isValidGitHubUrl(repositoryUrl)) {
        showMessage(
            "Please provide a valid public GitHub HTTPS repository URL.",
            "error"
        );
        return;
    }

    setLoading(true);

    showMessage(
        "Cloning and analyzing your repository. This may take a moment...",
        "loading"
    );

    elements.reportSection.classList.add("hidden");
    elements.emptyState.classList.add("hidden");

    try {

        // 1. Submit repository for analysis.

        const response = await fetch(API_BASE_URL, {

            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify({
                repositoryUrl: repositoryUrl
            })

        });

        const result = await parseResponse(response);

        if (!response.ok) {
            throw new Error(result.message || "Analysis failed.");
        }

        state.analysisId = result.analysisId;

        // 2. Retrieve report using the GET endpoint.

        const reportResponse = await fetch(
            `${API_BASE_URL}/${encodeURIComponent(state.analysisId)}/report`
        );

        const reportResult = await parseResponse(reportResponse);

        if (!reportResponse.ok) {
            throw new Error(
                reportResult.message || "Could not retrieve analysis report."
            );
        }

        // 3. Render the report.

        renderReport(repositoryUrl, reportResult);

        showMessage(
            "Repository analysis completed successfully.",
            "success"
        );

    } catch (error) {

        console.error("Repository analysis error:", error);

        showMessage(error.message, "error");

        elements.emptyState.classList.remove("hidden");

    } finally {

        setLoading(false);

    }
}


/* =========================================
   URL VALIDATION
========================================= */

function isValidGitHubUrl(value) {

    try {

        const url = new URL(value);

        if (url.protocol !== "https:") {
            return false;
        }

        if (url.hostname.toLowerCase() !== "github.com") {
            return false;
        }

        if (url.username || url.password || url.search || url.hash) {
            return false;
        }

        const parts = url.pathname
            .split("/")
            .filter(Boolean);

        return parts.length === 2 &&
            parts.every(part => part !== "." && part !== "..");

    } catch {
        return false;
    }
}


/* =========================================
   API RESPONSE HANDLING
========================================= */

async function parseResponse(response) {

    const contentType = response.headers.get("content-type") || "";

    if (!contentType.includes("application/json")) {

        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}.`);
        }

        throw new Error("Unexpected response format from the API.");
    }

    return response.json();
}


/* =========================================
   RENDER MAIN REPORT
========================================= */

function renderReport(repositoryUrl, report) {

    const statistics = report.repositoryStatistics;
    const java = report.javaAnalysis;

    if (!statistics || !java) {
        throw new Error("The API returned an incomplete report.");
    }

    renderRepositoryHeader(repositoryUrl);

    renderRepositoryStatistics(statistics);

    renderExtensionChart(statistics.extensionCounts || {});

    renderJavaAnalysis(java);

    renderImportantFiles(statistics.importantFiles || []);

    renderJavaFiles(java.files || []);

    elements.emptyState.classList.add("hidden");
    elements.reportSection.classList.remove("hidden");

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });

}


/* =========================================
   REPOSITORY HEADER
========================================= */

function renderRepositoryHeader(repositoryUrl) {

    const parts = new URL(repositoryUrl).pathname
        .split("/")
        .filter(Boolean);

    const repositoryName = parts[1];

    document.getElementById("repositoryName").textContent =
        repositoryName;

    document.getElementById("repositoryUrlDisplay").textContent =
        repositoryUrl;

}


/* =========================================
   REPOSITORY STATISTICS
========================================= */

function renderRepositoryStatistics(statistics) {

    document.getElementById("totalFiles").textContent =
        formatNumber(statistics.totalFiles);

    document.getElementById("totalDirectories").textContent =
        formatNumber(statistics.totalDirectories);

    const sizeInMB = statistics.totalBytes / (1024 * 1024);

    document.getElementById("totalSize").textContent =
        `${sizeInMB.toFixed(2)} MB`;

}


/* =========================================
   EXTENSION DISTRIBUTION
========================================= */

function renderExtensionChart(extensionCounts) {

    const chart = document.getElementById("extensionChart");

    chart.replaceChildren();

    const entries = Object.entries(extensionCounts)
        .sort((a, b) => b[1] - a[1]);

    if (entries.length === 0) {

        chart.textContent = "No file extension information available.";

        return;
    }

    const maximum = Math.max(...entries.map(entry => entry[1]));

    // Display the most common 8 extensions.
    entries.slice(0, 8).forEach(([extension, count]) => {

        const row = document.createElement("div");
        row.className = "extension-row";

        const name = document.createElement("span");
        name.className = "extension-name";
        name.textContent = extension;

        const track = document.createElement("div");
        track.className = "extension-track";

        const fill = document.createElement("div");
        fill.className = "extension-fill";

        fill.style.width = `${(count / maximum) * 100}%`;

        const countElement = document.createElement("span");
        countElement.className = "extension-count";
        countElement.textContent = count;

        track.appendChild(fill);

        row.append(name, track, countElement);

        chart.appendChild(row);

    });

}


/* =========================================
   JAVA INTELLIGENCE
========================================= */

function renderJavaAnalysis(java) {

    document.getElementById("totalJavaFiles").textContent =
        formatNumber(java.totalJavaFiles);

    document.getElementById("parsedFiles").textContent =
        formatNumber(java.successfullyParsedFiles);

    document.getElementById("failedFiles").textContent =
        formatNumber(java.failedFiles);

    document.getElementById("totalTypes").textContent =
        formatNumber(java.totalTypes);

    document.getElementById("totalMethods").textContent =
        formatNumber(java.totalMethods);

    const total = java.totalJavaFiles || 0;

    const success = java.successfullyParsedFiles || 0;

    const rate = total > 0
        ? (success / total) * 100
        : 0;

    document.getElementById("parsingRate").textContent =
        `${rate.toFixed(1)}%`;

    document.getElementById("parsingProgressBar").style.width =
        `${rate}%`;

}


/* =========================================
   IMPORTANT FILES
========================================= */

function renderImportantFiles(files) {

    const container = document.getElementById("importantFiles");

    container.replaceChildren();

    document.getElementById("importantCount").textContent =
        `${files.length} detected`;

    if (files.length === 0) {

        const empty = document.createElement("p");
        empty.className = "empty-info";
        empty.textContent = "No important configuration files detected.";

        container.appendChild(empty);

        return;
    }

    files.forEach(file => {

        const item = document.createElement("div");
        item.className = "important-file";

        const icon = document.createElement("span");
        icon.textContent = "▤";

        const name = document.createElement("span");
        name.textContent = file;

        item.append(icon, name);

        container.appendChild(item);

    });

}


/* =========================================
   JAVA SOURCE FILE TABLE
========================================= */

function renderJavaFiles(files) {

    state.javaFiles = files;

    state.currentPage = 1;

    document.getElementById("fileCount").textContent =
        `${files.length} files`;

    renderCurrentPage();

}


function renderCurrentPage() {

    const tbody = document.getElementById("javaFilesTable");

    tbody.replaceChildren();

    const totalPages = Math.max(
        1,
        Math.ceil(state.javaFiles.length / state.pageSize)
    );

    const start = (state.currentPage - 1) * state.pageSize;

    const end = start + state.pageSize;

    const currentFiles = state.javaFiles.slice(start, end);

    currentFiles.forEach(file => {

        const row = document.createElement("tr");

        const fileCell = createCell(file.fileName);

        const packageCell = createCell(file.packageName);
        packageCell.className = "package-name";

        const typesCell = createCell(
            (file.typeNames || []).join(", ") || "—"
        );
        typesCell.className = "type-list";

        const methodsCell = createCell(
            (file.methodNames || []).join(", ") || "—"
        );
        methodsCell.className = "method-list";

        const statusCell = document.createElement("td");

        const badge = document.createElement("span");

        badge.className = file.successfullyParsed
            ? "parse-status"
            : "parse-status failed";

        badge.textContent = file.successfullyParsed
            ? "Parsed"
            : "Failed";

        statusCell.appendChild(badge);

        if (!file.successfullyParsed && file.errors?.length) {

            statusCell.title = file.errors.join("\n");

        }

        row.append(
            fileCell,
            packageCell,
            typesCell,
            methodsCell,
            statusCell
        );

        tbody.appendChild(row);

    });

    if (state.javaFiles.length === 0) {

        const row = document.createElement("tr");

        const cell = createCell("No Java source files found.");

        cell.colSpan = 5;

        row.appendChild(cell);

        tbody.appendChild(row);

    }

    document.getElementById("tableSummary").textContent =
        state.javaFiles.length === 0
            ? "No Java files available"
            : `Showing ${start + 1}–${Math.min(end, state.javaFiles.length)} of ${state.javaFiles.length} files`;

    document.getElementById("pageNumber").textContent =
        `${state.currentPage} / ${totalPages}`;

    document.getElementById("previousPage").disabled =
        state.currentPage === 1;

    document.getElementById("nextPage").disabled =
        state.currentPage >= totalPages;

}


function createCell(value) {

    const cell = document.createElement("td");

    cell.textContent = value ?? "—";

    return cell;

}


function changePage(direction) {

    const totalPages = Math.max(
        1,
        Math.ceil(state.javaFiles.length / state.pageSize)
    );

    state.currentPage = Math.max(
        1,
        Math.min(totalPages, state.currentPage + direction)
    );

    renderCurrentPage();

}


/* =========================================
   UI HELPERS
========================================= */

function showMessage(message, type) {

    elements.message.textContent = message;

    elements.message.className = `message ${type}`;

}


function setLoading(loading) {

    elements.analyzeButton.disabled = loading;

    elements.buttonText.textContent = loading
        ? "Analyzing..."
        : "Analyze Repository";

    elements.buttonIcon.textContent = loading
        ? "..."
        : "→";

}


function formatNumber(number) {

    return Number(number || 0).toLocaleString("en-US");

}
