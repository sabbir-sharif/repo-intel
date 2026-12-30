package dev.repointel.analysis;

import java.nio.file.Path;
import java.util.List;

public record RepositoryScanResult(
        RepositoryReport report,
        List<Path> javaFiles
) {
}

