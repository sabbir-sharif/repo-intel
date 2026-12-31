package dev.repointel.api.dto;

import java.util.Map;
import java.util.Set;

public record RepositoryStatisticsResponse(

        int totalFiles,

        int totalDirectories,

        long totalBytes,

        Map<String, Long> extensionCounts,

        Set<String> importantFiles,

        int scanWarnings

) {
}
