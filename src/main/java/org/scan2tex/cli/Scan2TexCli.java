package org.scan2tex.cli;

import org.scan2tex.config.ConfigIO;
import org.scan2tex.config.ProjectConfig;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * scan2tex CLI entry point.
 *
 * <p>Pipeline commands: {@code init}, {@code extract}, {@code analyze},
 * {@code patch}, {@code generate} and the aggregate {@code build}.
 */
@Command(
        name = "scan2tex",
        mixinStandardHelpOptions = true,
        version = "scan2tex 0.1.0",
        description = "Stepwise conversion of scanned books into a LuaLaTeX project.",
        subcommands = {
                InitCommand.class,
                ExtractCommand.class,
                AnalyzeCommand.class,
                PatchCommand.class,
                GenerateCommand.class,
                BuildCommand.class
        }
)
public class Scan2TexCli implements Runnable {

    @Option(names = {"-w", "--workdir"}, description = "Working directory of the project (default: .)",
            scope = CommandLine.ScopeType.INHERIT)
    private java.nio.file.Path workdir = java.nio.file.Path.of(".");

    @Option(names = {"-c", "--config"}, description = "config.yaml path (default: <workdir>/config.yaml)",
            scope = CommandLine.ScopeType.INHERIT)
    private java.nio.file.Path configFile;

    @Override
    public void run() {
        new CommandLine(this).usage(System.out);
    }

    java.nio.file.Path resolveWorkdir() {
        return workdir.toAbsolutePath().normalize();
    }

    java.nio.file.Path resolveConfigFile() {
        return configFile != null ? configFile.toAbsolutePath().normalize()
                : resolveWorkdir().resolve("config.yaml");
    }

    ConfigIO configIO() {
        return new ConfigIO();
    }

    /** Raster DPI from config.yaml (default 300). */
    int rasterDpi() {
        try {
            java.nio.file.Path cfg = resolveConfigFile();
            if (java.nio.file.Files.exists(cfg)) {
                ProjectConfig pc = configIO().readYaml(cfg, ProjectConfig.class);
                return pc.getRasterDpi() > 0 ? pc.getRasterDpi() : 300;
            }
        } catch (Exception ignored) {
            // fall through to default
        }
        return 300;
    }

    public static void main(String[] args) {
        int exit = new CommandLine(new Scan2TexCli())
                .setExecutionExceptionHandler((ex, cmd, parseResult) -> {
                    System.err.println("error: " + AnalyzeCommand.rootMessage(ex));
                    return 1;
                })
                .execute(args);
        System.exit(exit);
    }
}