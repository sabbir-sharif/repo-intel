package dev.repointel.cli;

import dev.repointel.analysis.RepositoryReport;
import dev.repointel.analysis.RepositoryScanner;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;

@Command(
        name = "analyze",
        description = "Analyze a local repository"
)
public class AnalyzeCommand implements Callable<Integer> {

    @Parameters(
            index = "0",
            paramLabel = "REPOSITORY_PATH",
            description = "Path to the local repository"
    )
    private Path repositoryPath;

    @Override
    public Integer call() {

        try {

            RepositoryScanner scanner =
                    new RepositoryScanner();

            RepositoryReport report =
                    scanner.scan(repositoryPath);

            printReport(report);

            return 0;

        } catch (IllegalArgumentException | java.io.IOException e) {

            System.err.println(
                    "Analysis failed: " + e.getMessage()
            );

            return 1;
        }
    }

    private void printReport(RepositoryReport report) {

        System.out.println();
        System.out.println("========================================");
        System.out.println("       REPOSITORY INTELLIGENCE");
        System.out.println("========================================");

        System.out.println();

        System.out.println(
                "Repository: " +
                        report.repositoryPath().getFileName()
        );

        System.out.println();
        System.out.println("Repository Statistics");
        System.out.println("---------------------");

        System.out.println(
                "Total Files:       " + report.totalFiles()
        );

        System.out.println(
                "Total Directories: " + report.totalDirectories()
        );

        System.out.printf(
                Locale.ROOT,
                "Total Size:        %.2f MB%n",
                report.totalBytes() / (1024.0 * 1024.0)
        );

        System.out.println();
        System.out.println("File Extension Distribution");
        System.out.println("---------------------------");

        for (Map.Entry<String, Long> entry :
                report.extensionCounts().entrySet()) {

            System.out.printf(
                    "%-20s %d files%n",
                    entry.getKey(),
                    entry.getValue()
            );
        }

        System.out.println();
        System.out.println("Important Files");
        System.out.println("---------------");

        if (report.importantFiles().isEmpty()) {

            System.out.println("No important files detected.");

        } else {

            report.importantFiles().forEach(
                    file -> System.out.println("[FOUND] " + file)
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

