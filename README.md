# Repo-Intel

**An intelligent repository analysis tool designed to help developers understand unfamiliar codebases.**

Repo-Intel is a developer-focused software project that aims to analyze Git repositories, extract meaningful code structure, identify architectural components, and help developers understand how a software project is organized.

The project is being developed as a modular platform with three interfaces:

- Command-Line Interface (CLI)
- REST API
- Web Application

All three interfaces will share a reusable analysis engine, allowing repository analysis capabilities to remain independent of the user interface.

---

## Project Vision

Understanding an unfamiliar software repository can be time-consuming, especially when it contains hundreds or thousands of files.

Developers often need to manually investigate:

- Project structure and directory organization.
- Programming languages and frameworks.
- Classes, methods, interfaces, and dependencies.
- Relationships between different components.
- Application architecture and execution flow.
- Important configuration and build files.

GitHub Repository Intelligence aims to automate much of this exploration and provide structured insights into software repositories.

The long-term goal is to develop an AI-powered repository intelligence platform that can analyze codebases and answer questions about their implementation and architecture.

---

## Key Features

### 1. Repository Scanning

- Analyze repositories stored locally.
- Clone public GitHub repositories.
- Recursively discover repository files and directories.
- Calculate total file count, directory count, and repository size.
- Identify file extensions and their distribution.
- Detect important project configuration files.
- Exclude unnecessary directories such as `.git`, `target`, `build`, and `node_modules`.

### 2. Java Code Intelligence

Planned capabilities include:

- Parse Java source files using Abstract Syntax Trees (AST).
- Extract package declarations and imports.
- Identify classes, interfaces, enums, and records.
- Extract methods, constructors, and fields.
- Identify inheritance and implemented interfaces.
- Extract annotations and method signatures.
- Handle malformed Java source files without stopping the entire analysis.

### 3. Repository Architecture Analysis

Planned capabilities include:

- Identify major application components.
- Analyze package organization.
- Explore relationships between classes.
- Identify architectural layers.
- Generate structured repository architecture reports.

### 4. REST API

Planned capabilities include:

- Submit repositories for analysis.
- Track analysis progress and status.
- Retrieve completed analysis reports.
- Maintain repository analysis history.
- Support asynchronous analysis jobs.

### 5. Web Application

Planned capabilities include:

- Submit GitHub repository URLs.
- View repository analysis reports.
- Explore repository structure.
- Inspect extracted code information.
- Monitor analysis progress.
- Browse previous analyses.

### 6. AI-Powered Repository Q&A

Long-term planned capabilities include:

- Ask natural-language questions about repositories.
- Understand application functionality.
- Explain individual source files and classes.
- Explore authentication and authorization flows.
- Retrieve relevant code snippets.
- Generate answers grounded in repository source code with file and line references.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Primary programming language |
| Maven | Build and dependency management |
| Picocli | Command-line interface |
| JGit | Git repository operations |
| JavaParser | Java source-code parsing and AST analysis |
| Spring Boot | REST API development |
| Spring Data JPA | Database access |
| MySQL | Persistent data storage |
| React | Frontend development |
| TypeScript | Frontend programming language |
| JUnit 5 | Automated testing |
| Mockito | Mocking and isolated testing |
| Docker | Containerization |
| LLM API | AI-powered repository understanding |
| Embeddings and RAG | Contextual code retrieval and Q&A |

---

## System Architecture

The project follows a **Modular Monolith Architecture**.

Instead of creating independent microservices, the system will maintain a reusable application core shared by different interfaces.

```text
                 USER
                   |
       +-----------+-----------+
       |           |           |
      CLI        REST API    Web UI
    Picocli     Spring Boot  React + TS
       |           |           |
       +-----------+-----------+
                   |
           APPLICATION LAYER
                   |
           CORE ANALYSIS ENGINE
                   |
       +-----------+-----------+
       |           |           |
    Repository   Java Code   Architecture
     Scanning    Analysis     Analysis
       |           |           |
       +-----------+-----------+
                   |
           INFRASTRUCTURE
                   |
        +----------+----------+
        |          |          |
       JGit     Filesystem   MySQL
                              |
                        AI / RAG
```

### Architectural Principles

- Separation of concerns.
- Reusable application logic.
- Framework-independent analysis core.
- Clear boundaries between business logic and infrastructure.
- Extensible language-specific analysis modules.
- Maintainable and testable components.

---

## Project Structure

The target project structure is expected to evolve toward:

```text
repo-intelligence/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── dev/repointel/
│   │   │       │
│   │   │       ├── Main.java
│   │   │       │
│   │   │       ├── cli/
│   │   │       │   ├── RootCommand.java
│   │   │       │   └── AnalyzeCommand.java
│   │   │       │
│   │   │       ├── analysis/
│   │   │       │   ├── RepositoryScanner.java
│   │   │       │   ├── RepositoryReport.java
│   │   │       │   ├── RepositoryScanResult.java
│   │   │       │   │
│   │   │       │   └── code/
│   │   │       │       ├── JavaSourceAnalyzer.java
│   │   │       │       ├── JavaFileAnalysis.java
│   │   │       │       ├── RepositoryCodeAnalyzer.java
│   │   │       │       └── RepositoryCodeAnalysis.java
│   │   │       │
│   │   │       └── git/
│   │   │           └── GitRepositoryManager.java
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └── java/
│
├── pom.xml
└── README.md
```

This represents the intended direction, not the complete implemented structure.

---

## Current Development Status

The project is under active development.

### Implemented

- [x] Java 21 and Maven project setup.
- [x] Picocli command-line interface.
- [x] Repository scanning using Java NIO.
- [x] Repository statistics generation.
- [x] Important configuration file detection.
- [x] Ignoring unnecessary directories.
- [x] Public GitHub repository cloning using JGit.
- [x] Local and remote repository input handling.
- [x] JavaParser dependency integration.
- [x] Java source file discovery.
- [x] Structured repository scan results.
- [x] Successfully discovered 113 Java source files in a sample backend repository.

### In Progress

- [ ] Repository-level Java code analysis.
- [ ] Structured Java source extraction.
- [ ] Integration of JavaParser with repository analysis.
- [ ] Expanded repository intelligence reports.

### Planned

- [ ] Architecture analysis.
- [ ] Reusable application core.
- [ ] Spring Boot REST API.
- [ ] MySQL persistence.
- [ ] Asynchronous repository analysis.
- [ ] React + TypeScript web application.
- [ ] AI-powered repository Q&A.
- [ ] Retrieval-Augmented Generation (RAG).
- [ ] Comprehensive automated testing.
- [ ] Docker and deployment.
- [ ] CI/CD pipeline.

---

## Development Roadmap

The project is being developed in the following phases:

| Phase | Description |
|---|---|
| Phase 1 | Stabilize CLI foundation |
| Phase 2 | Build Java code intelligence |
| Phase 3 | Develop reusable application core |
| Phase 4 | Build Spring Boot REST API |
| Phase 5 | Add MySQL persistence and asynchronous jobs |
| Phase 6 | Develop React + TypeScript web application |
| Phase 7 | Implement AI-powered repository Q&A |
| Phase 8 | Production readiness |
| Phase 9 | Dedicated testing and quality assurance |

---

## Getting Started

### Prerequisites

- Java 21 or later
- Maven
- Git

### Build the Project

```bash
mvn clean compile
```

### Run the CLI

Analyze a local repository:

```bash
mvn exec:java "-Dexec.args=analyze C:\path\to\repository"
```

Analyze a public GitHub repository:

```bash
mvn exec:java "-Dexec.args=analyze https://github.com/owner/repository.git"
```

The CLI currently supports repository scanning and Java source file discovery.

to run REST Api
```bash
mvn spring-boot:run "-Dspring-boot.run.main-class=dev.repointel.api.RepositoryIntelligenceApiApplication"
```
---

## Learning and Engineering Goals

This project is also an opportunity to apply real-world software engineering principles, including:

- Object-oriented design.
- Clean code and separation of concerns.
- Modular monolith architecture.
- AST-based source-code analysis.
- Git integration.
- RESTful API design.
- Database modeling.
- Asynchronous processing.
- AI integration and RAG.
- Software testing and quality assurance.
- Production deployment.

The focus is not simply on building a working application, but on developing a maintainable system with sound architectural decisions.

---

## Project Status

**Active Development — Early Implementation Stage**

The CLI foundation and initial Java source analysis infrastructure are implemented. Additional analysis capabilities and platform interfaces are under development.

---

*GitHub Repository Intelligence — Making unfamiliar codebases easier to understand.*