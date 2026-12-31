package dev.repointel.api.service;

import dev.repointel.analysis.RepositoryReport;
import dev.repointel.analysis.RepositoryScanResult;
import dev.repointel.analysis.RepositoryScanner;
import dev.repointel.analysis.code.JavaFileAnalysis;
import dev.repointel.analysis.code.RepositoryCodeAnalysis;
import dev.repointel.analysis.code.RepositoryCodeAnalyzer;
import dev.repointel.api.dto.AnalysisReportResponse;
import dev.repointel.api.dto.AnalysisRequest;
import dev.repointel.api.dto.AnalysisResponse;
import dev.repointel.api.dto.JavaAnalysisResponse;
import dev.repointel.api.dto.RepositoryStatisticsResponse;
import dev.repointel.api.exception.RepositoryAnalysisException;
import dev.repointel.git.GitRepositoryManager;

import org.eclipse.jgit.api.errors.GitAPIException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AnalysisService {

    private final GitRepositoryManager gitRepositoryManager;
    private final RepositoryScanner repositoryScanner;
    private final RepositoryCodeAnalyzer repositoryCodeAnalyzer;

    /*
     * Temporary in-memory report storage.
     * This will be replaced with MySQL later.
     */
    private final Map<UUID, AnalysisReportResponse> reports =
            new ConcurrentHashMap<>();

    public AnalysisService(
            GitRepositoryManager gitRepositoryManager,
            RepositoryScanner repositoryScanner,
            RepositoryCodeAnalyzer repositoryCodeAnalyzer
    ) {

        this.gitRepositoryManager = gitRepositoryManager;
        this.repositoryScanner = repositoryScanner;
        this.repositoryCodeAnalyzer = repositoryCodeAnalyzer;
    }

    public AnalysisResponse analyze(AnalysisRequest request) {

        Path temporaryDirectory = null;

        try {

            // Step 1: Create an isolated temporary directory.
            temporaryDirectory =
                    Files.createTempDirectory("repo-intel-api-");

            Path cloneDestination =
                    temporaryDirectory.resolve("repository");

            // Step 2: Clone the GitHub repository.
            Path repositoryPath =
                    gitRepositoryManager.cloneRepository(
                            request.repositoryUrl(),
                            cloneDestination
                    );

            // Step 3: Scan repository files.
            RepositoryScanResult scanResult =
                    repositoryScanner.scan(repositoryPath);

            // Step 4: Analyze Java source files.
            RepositoryCodeAnalysis codeAnalysis =
                    repositoryCodeAnalyzer.analyze(scanResult);

            // Step 5: Convert internal results into API DTOs.
            AnalysisReportResponse report =
                    buildReport(scanResult.report(), codeAnalysis);

            // Step 6: Store report with a unique identifier.
            UUID analysisId = UUID.randomUUID();

            reports.put(analysisId, report);

            // Step 7: Return API response.
            return new AnalysisResponse(
                    analysisId,
                    "COMPLETED",
                    Instant.now(),
                    report
            );

        } catch (GitAPIException | IOException exception) {

            throw new RepositoryAnalysisException(
                    "Repository analysis failed: " + exception.getMessage(),
                    exception
            );

        } finally {

            // Temporary cloned files are no longer needed.
            if (temporaryDirectory != null) {
                deleteDirectory(temporaryDirectory);
            }
        }
    }

    public AnalysisReportResponse getReport(UUID analysisId) {

        AnalysisReportResponse report = reports.get(analysisId);

        if (report == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Analysis report not found: " + analysisId
            );
        }

        return report;
    }

    private AnalysisReportResponse buildReport(
            RepositoryReport repositoryReport,
            RepositoryCodeAnalysis codeAnalysis
    ) {

        RepositoryStatisticsResponse statistics =
                new RepositoryStatisticsResponse(
                        repositoryReport.totalFiles(),
                        repositoryReport.totalDirectories(),
                        repositoryReport.totalBytes(),
                        repositoryReport.extensionCounts(),
                        repositoryReport.importantFiles(),
                        repositoryReport.scanWarnings()
                );

        long totalTypes = codeAnalysis.javaFileAnalyses()
                .stream()
                .filter(JavaFileAnalysis::successfullyParsed)
                .mapToLong(file -> file.typeNames().size())
                .sum();

        long totalMethods = codeAnalysis.javaFileAnalyses()
                .stream()
                .filter(JavaFileAnalysis::successfullyParsed)
                .mapToLong(file -> file.methodNames().size())
                .sum();

        List<JavaAnalysisResponse.JavaFileSummary> fileSummaries =
                codeAnalysis.javaFileAnalyses()
                        .stream()
                        .map(this::toFileSummary)
                        .toList();

        JavaAnalysisResponse javaAnalysis =
                new JavaAnalysisResponse(
                        codeAnalysis.totalJavaFiles(),
                        codeAnalysis.successfullyParsedFiles(),
                        codeAnalysis.failedFiles(),
                        totalTypes,
                        totalMethods,
                        fileSummaries
                );

        return new AnalysisReportResponse(
                statistics,
                javaAnalysis
        );
    }

    private JavaAnalysisResponse.JavaFileSummary toFileSummary(
            JavaFileAnalysis file
    ) {

        return new JavaAnalysisResponse.JavaFileSummary(
                file.filePath().getFileName().toString(),
                file.packageName(),
                file.typeNames(),
                file.methodNames(),
                file.successfullyParsed(),
                file.errors()
        );
    }

    private void deleteDirectory(Path directory) {

        try {

            Files.walkFileTree(
                    directory,
                    new SimpleFileVisitor<>() {

                        @Override
                        public FileVisitResult visitFile(
                                Path file,
                                BasicFileAttributes attributes
                        ) throws IOException {

                            Files.delete(file);

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult postVisitDirectory(
                                Path dir,
                                IOException exception
                        ) throws IOException {

                            if (exception != null) {
                                throw exception;
                            }

                            Files.delete(dir);

                            return FileVisitResult.CONTINUE;
                        }
                    }
            );

        } catch (IOException ignored) {
            // Cleanup failure must not hide the original analysis result.
        }
    }
}

