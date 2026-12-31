
package dev.repointel.cli;

import dev.repointel.analysis.RepositoryReport;
import dev.repointel.analysis.RepositoryScanResult;
import dev.repointel.analysis.RepositoryScanner;
import dev.repointel.analysis.code.JavaFileAnalysis;
import dev.repointel.analysis.code.RepositoryCodeAnalysis;
import dev.repointel.analysis.code.RepositoryCodeAnalyzer;
import dev.repointel.git.GitRepositoryManager;

import org.eclipse.jgit.api.errors.GitAPIException;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.Callable;

@Command(
        name = "analyze",
        description = "Analyze a local or remote Git repository."
)
public class AnalyzeCommand implements Callable<Integer> {

    private static final Path CLONE_BASE_DIRECTORY =
            Path.of("F:\\Course\\Java\\Repo-Intel");

    @Parameters(
            index = "0",
            description = "Local repository path or GitHub HTTPS URL"
    )
    private String repositoryLocation;

    private final RepositoryScanner repositoryScanner =
            new RepositoryScanner();

    private final GitRepositoryManager gitRepositoryManager =
            new GitRepositoryManager();

    private final RepositoryCodeAnalyzer repositoryCodeAnalyzer =
            new RepositoryCodeAnalyzer();

    @Override
    public Integer call() {

        try {

            Path repositoryPath = resolveRepositoryLocation();

            // Step 1: Discover repository files.
            RepositoryScanResult scanResult =
                    repositoryScanner.scan(repositoryPath);

            // Step 2: Generate repository statistics.
            RepositoryReport report = scanResult.report();

            // Step 3: Analyze Java source files.
            RepositoryCodeAnalysis codeAnalysis =
                    repositoryCodeAnalyzer.analyze(scanResult);

            // Step 4: Display both reports.
            printReport(report);
            printCodeAnalysis(codeAnalysis);

            return 0;

        } catch (IllegalArgumentException exception) {

            System.err.println(
                    "Invalid input: " + exception.getMessage()
            );

            return 2;

        } catch (GitAPIException exception) {

            System.err.println(
                    "Git operation failed: " + exception.getMessage()
            );

            return 1;

        } catch (IOException exception) {

            System.err.println(
                    "Repository analysis failed: " + exception.getMessage()
            );

            return 1;
        }
    }

    /**
     * Resolve the user's input into a local repository directory.
     *
     * If input is a GitHub URL, clone it first.
     * Otherwise, treat it as a local filesystem path.
     */
    private Path resolveRepositoryLocation()
            throws GitAPIException, IOException {

        String location = repositoryLocation.trim();

        if (location.isBlank()) {
            throw new IllegalArgumentException(
                    "Repository location cannot be empty."
            );
        }

        URI uri;

        try {
            uri = URI.create(location);
        } catch (IllegalArgumentException exception) {
            return validateLocalPath(Path.of(location));
        }

        if (uri.getScheme() != null) {

            Path destination = createCloneDestination(location);

            System.out.println("Cloning repository...");
            System.out.println("Clone destination: " + destination);

            return gitRepositoryManager.cloneRepository(
                    location,
                    destination
            );
        }

        return validateLocalPath(Path.of(location));
    }

    /**
     * Validate a local repository directory.
     */
    private Path validateLocalPath(Path path) {

        Path normalized = path.toAbsolutePath().normalize();

        if (!Files.exists(normalized)) {
            throw new IllegalArgumentException(
                    "Repository path does not exist: " + normalized
            );
        }

        if (!Files.isDirectory(normalized)) {
            throw new IllegalArgumentException(
                    "Repository path is not a directory: " + normalized
            );
        }

        return normalized;
    }

    /**
     * Generate a unique clone destination.
     */
    private Path createCloneDestination(String repositoryUrl)
            throws IOException {

        URI uri = URI.create(repositoryUrl);

        String repositoryPath = uri.getPath();

        String repositoryName = repositoryPath
                .substring(repositoryPath.lastIndexOf('/') + 1);

        if (repositoryName.endsWith(".git")) {
            repositoryName = repositoryName.substring(
                    0,
                    repositoryName.length() - 4
            );
        }

        repositoryName = repositoryName.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        // Create the base clone directory if it does not exist.
        Files.createDirectories(CLONE_BASE_DIRECTORY);

        return CLONE_BASE_DIRECTORY.resolve(
                repositoryName + "-" + uniqueId
        );
    }

    /**
     * Display the repository analysis report.
     */
    private void printReport(RepositoryReport report) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       REPOSITORY INTELLIGENCE");
        System.out.println("========================================");

        System.out.println();
        System.out.println(
                "Repository: " + report.repositoryPath().getFileName()
        );

        System.out.println();
        System.out.println("Repository Statistics");
        System.out.println("---------------------");

        System.out.printf(
                "Total Files:       %d%n",
                report.totalFiles()
        );

        System.out.printf(
                "Total Directories: %d%n",
                report.totalDirectories()
        );

        System.out.printf(
                "Total Size:        %.2f MB%n",
                report.totalBytes() / (1024.0 * 1024.0)
        );

        System.out.println();
        System.out.println("File Extension Distribution");
        System.out.println("---------------------------");

        report.extensionCounts().forEach((extension, count) ->
                System.out.printf(
                        "%-20s %d files%n",
                        extension,
                        count
                )
        );

        System.out.println();
        System.out.println("Important Files");
        System.out.println("---------------");

        if (report.importantFiles().isEmpty()) {
            System.out.println("No important files detected.");
        } else {
            report.importantFiles().forEach(file ->
                    System.out.println("[FOUND] " + file)
            );
        }

        System.out.println();
        System.out.println(
                "Scan warnings: " + report.scanWarnings()
        );

        System.out.println();
        System.out.println("========================================");
        System.out.println("Analysis completed!");
        System.out.println("========================================");
    }

    private void printCodeAnalysis(
            RepositoryCodeAnalysis codeAnalysis
    ) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("          JAVA CODE INTELLIGENCE");
        System.out.println("========================================");

        System.out.println();

        System.out.println(
                "Total Java Files: " +
                        codeAnalysis.totalJavaFiles()
        );

        System.out.println(
                "Successfully Parsed: " +
                        codeAnalysis.successfullyParsedFiles()
        );

        System.out.println(
                "Failed to Parse: " +
                        codeAnalysis.failedFiles()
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

        System.out.println("Total Types: " + totalTypes);
        System.out.println("Total Methods: " + totalMethods);

        System.out.println();
        System.out.println("Java File Details");
        System.out.println("-----------------");

        codeAnalysis.javaFileAnalyses()
                .stream()
                .limit(10)
                .forEach(file -> {

                    System.out.println();

                    System.out.println(
                            "File: " + file.filePath().getFileName()
                    );

                    if (file.successfullyParsed()) {

                        System.out.println(
                                "Package: " + file.packageName()
                        );

                        System.out.println(
                                "Types: " + file.typeNames()
                        );

                        System.out.println(
                                "Methods: " + file.methodNames()
                        );

                    } else {

                        System.out.println("Parsing failed.");

                        file.errors().forEach(error ->
                                System.out.println("Error: " + error)
                        );
                    }
                });

        if (codeAnalysis.totalJavaFiles() > 10) {
            System.out.println();
            System.out.println(
                    "... " +
                            (codeAnalysis.totalJavaFiles() - 10) +
                            " additional Java files not displayed."
            );
        }

        System.out.println();
        System.out.println("========================================");
    }
}
