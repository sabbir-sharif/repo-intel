package dev.repointel.analysis.code;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.Problem;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class JavaSourceAnalyzer {

    private final JavaParser parser;

    public JavaSourceAnalyzer() {
        ParserConfiguration configuration =
                new ParserConfiguration()
                        .setLanguageLevel(
                                ParserConfiguration.LanguageLevel.JAVA_21
                        );

        this.parser = new JavaParser(configuration);
    }

    public JavaFileAnalysis analyze(Path javaFile) throws IOException {

        Path normalizedPath =
                javaFile.toAbsolutePath().normalize();

        ParseResult<CompilationUnit> parseResult =
                parser.parse(normalizedPath);

        // Handle parsing failure
        if (parseResult.getResult().isEmpty()) {

            List<String> errors = parseResult.getProblems()
                    .stream()
                    .map(Problem::getMessage)
                    .toList();

            return new JavaFileAnalysis(
                    normalizedPath,
                    "",
                    List.of(),
                    List.of(),
                    List.of(),
                    false,
                    errors
            );
        }

        // Get the parsed Java structure
        CompilationUnit compilationUnit =
                parseResult.getResult().get();

        // Extract package name
        String packageName = compilationUnit
                .getPackageDeclaration()
                .map(declaration -> declaration.getNameAsString())
                .orElse("(default package)");

        // Extract imports
        List<String> imports = compilationUnit
                .getImports()
                .stream()
                .map(this::formatImport)
                .toList();

        // Extract top-level type names
        List<String> typeNames = compilationUnit
                .getTypes()
                .stream()
                .map(TypeDeclaration::getNameAsString)
                .toList();

        // Extract method names
        List<String> methodNames = compilationUnit
                .findAll(MethodDeclaration.class)
                .stream()
                .map(MethodDeclaration::getNameAsString)
                .toList();

        return new JavaFileAnalysis(
                normalizedPath,
                packageName,
                imports,
                typeNames,
                methodNames,
                true,
                List.of()
        );
    }

    private String formatImport(ImportDeclaration declaration) {

        String importName = declaration.getNameAsString();

        if (declaration.isAsterisk()) {
            importName += ".*";
        }

        if (declaration.isStatic()) {
            importName = "static " + importName;
        }

        return importName;
    }
}

