# GitHub Repository Intelligence

A Java-based tool for analyzing software repositories and helping developers understand unfamiliar codebases. It provides repository scanning, Java source analysis, GitHub integration, and access through both CLI and REST API interfaces.

## Features

- **Repository Scanning:** Collect file counts, directory counts, repository size, and file extension statistics.
- **GitHub Integration:** Clone public GitHub repositories using JGit.
- **Java Source Analysis:** Extract package names, imports, type names, and method names using JavaParser.
- **Command-Line Interface:** Analyze local and remote repositories from the terminal.
- **REST API:** Expose repository analysis functionality through a Spring Boot API.
- **Modular Architecture:** Separate analysis, Git operations, CLI, and API components.

## Tech Stack

- Java 21
- Spring Boot
- Maven
- Picocli 4.7.6
- JGit 7.8.1
- JavaParser 3.29.0

## Project Structure

```text
dev.repointel/
├── analysis/
│   ├── code/
│   ├── RepositoryReport
│   ├── RepositoryScanner
│   └── RepositoryScanResult
├── api/
│   ├── config/
│   ├── controller/
│   ├── dto/
│   ├── exception/
│   ├── service/
│   └── RepositoryIntelligenceApiApplication
├── cli/
│   ├── AnalyzeCommand
│   └── RootCommand
├── git/
│   └── GitRepositoryManager
└── Main
```

## Getting Started

### Prerequisites

- Java 21
- Maven
- Git

### Build

```bash
mvn clean package
```

### CLI Usage

Analyze a local repository:

```powershell
mvn exec:java "-Dexec.args=analyze F:\Course\Java\E-Commerce-backend"
```

Analyze a public GitHub repository:

```powershell
mvn exec:java "-Dexec.args=analyze https://github.com/owner/repository"
```

## Architecture

The project follows a **modular monolith architecture**. The CLI and REST API provide separate interfaces while sharing the underlying repository analysis and Git functionality.

## Development Status

| Component | Status |
|---|---|
| Repository scanning | Implemented |
| GitHub cloning | Implemented |
| Java source analysis | Implemented |
| CLI | Implemented |
| REST API | Implemented |
| Web UI | Implemented |
| AI-powered repository Q&A | Planned |
| Automated test suite | Planned |

## Future Improvements

- Deeper Java code and dependency analysis
- AI-powered repository exploration
- Automated testing

## Contributing

1. Fork the repository.
2. Create a feature branch.
3. Make and verify your changes.
4. Commit and push your changes.
5. Submit a pull request.
