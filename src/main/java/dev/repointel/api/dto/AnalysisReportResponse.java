package dev.repointel.api.dto;

public record AnalysisReportResponse(

        RepositoryStatisticsResponse repositoryStatistics,

        JavaAnalysisResponse javaAnalysis

) {
}

