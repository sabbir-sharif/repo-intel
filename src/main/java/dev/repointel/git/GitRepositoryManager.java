package dev.repointel.git;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class GitRepositoryManager {

    /**
     * Clones a public GitHub repository into the given destination.
     *
     * @param repositoryUrl HTTPS URL of the GitHub repository
     * @param destination  local directory where the repository will be cloned
     * @return path to the cloned repository's working directory
     */
    public Path cloneRepository(String repositoryUrl, Path destination)
            throws GitAPIException, IOException {

        validateGitHubUrl(repositoryUrl);

        Path target = destination.toAbsolutePath().normalize();

        // Create the parent directory if it does not exist.
        Path parent = target.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        // JGit requires the clone destination to be absent or empty.
        if (Files.exists(target)) {
            if (!Files.isDirectory(target)) {
                throw new IllegalArgumentException(
                        "Clone destination is not a directory: " + target
                );
            }

            try (Stream<Path> contents = Files.list(target)) {
                if (contents.findAny().isPresent()) {
                    throw new IllegalArgumentException(
                            "Clone destination is not empty: " + target
                    );
                }
            }
        }

        System.out.println("Cloning repository...");
        System.out.println("Source: " + repositoryUrl);
        System.out.println("Destination: " + target);

        try (Git git = Git.cloneRepository()
                .setURI(repositoryUrl)
                .setDirectory(target.toFile())
                .setDepth(1)
                .setTimeout(60)
                .call()) {

            return git.getRepository()
                    .getWorkTree()
                    .toPath()
                    .toAbsolutePath()
                    .normalize();
        }
    }

    private void validateGitHubUrl(String repositoryUrl) {

        if (repositoryUrl == null || repositoryUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "Repository URL cannot be empty."
            );
        }

        try {
            URI uri = URI.create(repositoryUrl.trim());

            boolean valid =
                    "https".equalsIgnoreCase(uri.getScheme())
                            && "github.com".equalsIgnoreCase(uri.getHost())
                            && uri.getUserInfo() == null
                            && uri.getQuery() == null
                            && uri.getFragment() == null
                            && uri.getPath() != null
                            && uri.getPath().split("/").length >= 3;

            if (!valid) {
                throw new IllegalArgumentException(
                        "Please provide a valid public GitHub HTTPS URL."
                );
            }

        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid GitHub repository URL: " + repositoryUrl,
                    exception
            );
        }
    }
}

