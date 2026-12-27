package dev.repointel.cli;

import picocli.CommandLine.Command;
import picocli.CommandLine;

@Command(
        name = "repo-intel",
        description = "AI-powered GitHub repository intelligence CLI",
        mixinStandardHelpOptions = true,
        version = "repo-intel 0.1.0",
        subcommands = {
                AnalyzeCommand.class
        }
)
public class RootCommand implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }
}

