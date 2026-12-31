package dev.repointel.api.dto;

import java.util.List;

public record JavaAnalysisResponse(

        int totalJavaFiles,

        long successfullyParsedFiles,

        long failedFiles,

        long totalTypes,

        long totalMethods,

        List<JavaFileSummary> files

) {

    public record JavaFileSummary(

            String fileName,

            String packageName,

            List<String> typeNames,

            List<String> methodNames,

            boolean successfullyParsed,

            List<String> errors

    ) {
    }
}

