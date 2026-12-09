package org.scan2tex.cli;

import org.scan2tex.config.ConfigIO;
import org.scan2tex.config.FontConfig;
import org.scan2tex.config.ProjectConfig;
import org.scan2tex.patch.PatchFile;
import org.scan2tex.patch.PatchRule;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Option;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * {@code init}: creates template {@code config.yaml} and {@code patches.yaml}
 * in the working directory. Existing files are never overwritten.
 */
@Command(name = "init", mixinStandardHelpOptions = true, description = "Create template config.yaml and patches.yaml in the workdir.")
public class InitCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @Option(names = {"-f", "--force"}, description = "Overwrite existing template files.")
    private boolean force;

    @Override
    public void run() {
        Path workdir = parent.resolveWorkdir();
        try {
            Files.createDirectories(workdir);
            createIfAbsent(workdir.resolve("config.yaml"), templateConfig(), force);
            createIfAbsent(workdir.resolve("patches.yaml"), templatePatches(), force);
            System.out.println("Initialized project in " + workdir);
        } catch (IOException e) {
            System.err.println("init failed: " + AnalyzeCommand.rootMessage(e));
            throw new IllegalStateException(e);
        }
    }

    private void createIfAbsent(Path file, String content, boolean overwrite) throws IOException {
        if (Files.exists(file) && !overwrite) {
            System.out.println("Keeping existing " + file.getFileName());
            return;
        }
        Files.writeString(file, content);
        System.out.println("Wrote " + file);
    }

    private String templateConfig() {
        ProjectConfig cfg = new ProjectConfig();
        cfg.setTitle("Название книги");
        cfg.setAuthor("Имя автора");
        cfg.setLanguages(List.of("russian", "english"));
        FontConfig fonts = new FontConfig();
        fonts.setMainFont("Latin Modern Roman");
        fonts.setMonoFont("Latin Modern Mono");
        cfg.setFonts(fonts);
        try {
            return parent.configIO().yamlMapper().writerWithDefaultPrettyPrinter()
                    .writeValueAsString(cfg) + "\n";
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private String templatePatches() {
        PatchFile patches = new PatchFile();
        PatchRule rule = new PatchRule();
        rule.setComment("Example: fix a recurring OCR error on page 7");
        rule.setMatch("u");
        rule.setReplacement("ш");
        rule.setPage(7);
        patches.getRules().add(rule);
        try {
            return parent.configIO().yamlMapper().writerWithDefaultPrettyPrinter()
                    .writeValueAsString(patches) + "\n";
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}