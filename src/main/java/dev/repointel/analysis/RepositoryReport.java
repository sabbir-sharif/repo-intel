package dev.repointel.analysis;

import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public record RepositoryReport(
        Path repositoryPath,
        int totalFiles,
        int totalDirectories,
        long totalBytes,
        Map<String, Long> extensionCounts,
        Set<String> importantFiles,
        int scanWarnings
) {
}

