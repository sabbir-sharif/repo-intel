package dev.repointel.analysis.code;

import java.nio.file.Path;
import java.util.List;

public record RepositoryCodeAnalysis(
        Path repositoryPath,
        List<JavaFileAnalysis> javaFileAnalyses
) {

    public RepositoryCodeAnalysis {
        javaFileAnalyses = List.copyOf(javaFileAnalyses);
    }

    public int totalJavaFiles() {
        return javaFileAnalyses.size();
    }

    public long successfullyParsedFiles() {
        return javaFileAnalyses.stream()
                .filter(JavaFileAnalysis::successfullyParsed)
                .count();
    }

    public long failedFiles() {
        return totalJavaFiles() - successfullyParsedFiles();
    }
}

