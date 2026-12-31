package dev.repointel.api.config;

import dev.repointel.analysis.RepositoryScanner;
import dev.repointel.analysis.code.RepositoryCodeAnalyzer;
import dev.repointel.git.GitRepositoryManager;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnalysisConfiguration {

    @Bean
    public RepositoryScanner repositoryScanner() {
        return new RepositoryScanner();
    }

    @Bean
    public GitRepositoryManager gitRepositoryManager() {
        return new GitRepositoryManager();
    }

    @Bean
    public RepositoryCodeAnalyzer repositoryCodeAnalyzer() {
        return new RepositoryCodeAnalyzer();
    }
}

