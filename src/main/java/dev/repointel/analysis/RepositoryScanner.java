
package dev.repointel.analysis;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class RepositoryScanner {

    private static final Set<String> IGNORED_DIRECTORIES =
            Set.of(
                    ".git",
                    ".idea",
                    ".gradle",
                    "target",
                    "build",
                    "node_modules",
                    "dist",
                    "out"
            );

    private static final Set<String> IMPORTANT_FILES =
            Set.of(
                    "README.md",
                    "pom.xml",
                    "build.gradle",
                    "build.gradle.kts",
                    "settings.gradle",
                    "package.json",
                    "pyproject.toml",
                    "requirements.txt",
                    "Dockerfile",
                    "docker-compose.yml",
                    "application.yml",
                    "application.properties",
                    "go.mod",
                    "Cargo.toml"
            );

    public RepositoryScanResult scan(Path repositoryPath)
            throws IOException {

        Path root = repositoryPath
                .toAbsolutePath()
                .normalize();

        if (!Files.exists(root)) {
            throw new IllegalArgumentException(
                    "Repository path does not exist: " + root
            );
        }

        if (!Files.isDirectory(root)) {
            throw new IllegalArgumentException(
                    "Provided path is not a directory: " + root
            );
        }

        int[] fileCount = {0};
        int[] directoryCount = {0};
        int[] warnings = {0};

        long[] totalBytes = {0L};

        Map<String, Long> extensionCounts =
                new TreeMap<>();

        Set<String> importantFiles =
                new TreeSet<>();

        List<Path> javaFiles =
                new ArrayList<>();

        Files.walkFileTree(
                root,
                new SimpleFileVisitor<>() {

                    @Override
                    public FileVisitResult preVisitDirectory(
                            Path dir,
                            BasicFileAttributes attrs
                    ) {

                        if (!dir.equals(root)) {

                            String directoryName =
                                    dir.getFileName().toString();

                            if (IGNORED_DIRECTORIES.contains(
                                    directoryName
                            )) {
                                return FileVisitResult.SKIP_SUBTREE;
                            }

                            directoryCount[0]++;
                        }

                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFile(
                            Path file,
                            BasicFileAttributes attrs
                    ) {

                        if (!attrs.isRegularFile()) {
                            return FileVisitResult.CONTINUE;
                        }

                        fileCount[0]++;
                        totalBytes[0] += attrs.size();

                        String fileName =
                                file.getFileName().toString();

                        String extension =
                                getExtension(fileName);

                        extensionCounts.merge(
                                extension,
                                1L,
                                Long::sum
                        );

                        if (IMPORTANT_FILES.contains(fileName)) {
                            importantFiles.add(
                                    root.relativize(file).toString()
                            );
                        }

                        // Collect Java source file paths.
                        if (fileName.toLowerCase(Locale.ROOT)
                                .endsWith(".java")) {

                            javaFiles.add(file);
                        }

                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(
                            Path file,
                            IOException exception
                    ) {

                        warnings[0]++;

                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult postVisitDirectory(
                            Path dir,
                            IOException exception
                    ) {

                        if (exception != null) {
                            warnings[0]++;
                        }

                        return FileVisitResult.CONTINUE;
                    }
                }
        );

        RepositoryReport report = new RepositoryReport(
                root,
                fileCount[0],
                directoryCount[0],
                totalBytes[0],
                Collections.unmodifiableMap(
                        new TreeMap<>(extensionCounts)
                ),
                Collections.unmodifiableSet(
                        new TreeSet<>(importantFiles)
                ),
                warnings[0]
        );

        return new RepositoryScanResult(
                report,
                List.copyOf(javaFiles)
        );
    }

    private String getExtension(String fileName) {

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex <= 0) {
            return "[no extension]";
        }

        return fileName
                .substring(dotIndex)
                .toLowerCase(Locale.ROOT);
    }
}
