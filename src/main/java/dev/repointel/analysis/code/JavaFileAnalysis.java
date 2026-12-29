package dev.repointel.analysis.code;

import java.nio.file.Path;
import java.util.List;

public record JavaFileAnalysis(
        Path filePath,
        String packageName,
        List<String> imports,
        List<String> typeNames,
        List<String> methodNames,
        boolean successfullyParsed,
        List<String> errors
) {
}