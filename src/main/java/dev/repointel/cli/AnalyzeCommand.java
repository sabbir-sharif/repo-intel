
package dev.repointel.cli;

import dev.repointel.analysis.RepositoryReport;
import dev.repointel.analysis.RepositoryScanResult;
import dev.repointel.analysis.RepositoryScanner;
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

    @Parameters(
            index = "0",
            description = "Local repository path or GitHub HTTPS URL"
    )
    private String repositoryLocation;

    private final RepositoryScanner repositoryScanner =
            new RepositoryScanner();

    private final GitRepositoryManager gitRepositoryManager =
            new GitRepositoryManager();

    @Override
    public Integer call() {

        try {

            Path repositoryPath = resolveRepositoryLocation();

            // Scan the repository and collect Java source paths.
            RepositoryScanResult scanResult =
                    repositoryScanner.scan(repositoryPath);

            RepositoryReport report = scanResult.report();

            printReport(report);

            // Display the number of discovered Java source files.
            System.out.println();
            System.out.println(
                    "Java Source Files: " +
                            scanResult.javaFiles().size()
            );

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
    private Path createCloneDestination(String repositoryUrl) {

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

        return Path.of(
                System.getProperty("user.home"),
                ".repo-intel",
                "clones",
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
}
