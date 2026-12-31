package dev.repointel.analysis.code;

import dev.repointel.analysis.RepositoryScanResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RepositoryCodeAnalyzer {

    private final JavaSourceAnalyzer javaSourceAnalyzer;

    public RepositoryCodeAnalyzer() {
        this.javaSourceAnalyzer = new JavaSourceAnalyzer();
    }

    public RepositoryCodeAnalysis analyze(
            RepositoryScanResult scanResult
    ) {

        List<JavaFileAnalysis> results = new ArrayList<>();

        for (Path javaFile : scanResult.javaFiles()) {

            try {

                JavaFileAnalysis fileAnalysis =
                        javaSourceAnalyzer.analyze(javaFile);

                results.add(fileAnalysis);

            } catch (IOException exception) {

                JavaFileAnalysis failedAnalysis =
                        new JavaFileAnalysis(
                                javaFile.toAbsolutePath().normalize(),
                                "",
                                List.of(),
                                List.of(),
                                List.of(),
                                false,
                                List.of(
                                        "Could not read Java source file: "
                                                + exception.getMessage()
                                )
                        );

                results.add(failedAnalysis);
            }
        }

        return new RepositoryCodeAnalysis(
                scanResult.report().repositoryPath(),
                results
        );
    }
}

