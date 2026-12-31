package dev.repointel.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AnalysisRequest(

        @NotBlank(message = "Repository URL is required.")
        String repositoryUrl

) {
}

