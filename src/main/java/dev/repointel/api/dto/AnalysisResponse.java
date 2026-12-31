package dev.repointel.api.dto;

import java.time.Instant;
import java.util.UUID;

public record AnalysisResponse(

        UUID analysisId,

        String status,

        Instant analyzedAt,

        AnalysisReportResponse report

) {
}

