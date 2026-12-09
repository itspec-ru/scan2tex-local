package org.scan2tex.cli;

import org.scan2tex.config.ProjectConfig;
import org.scan2tex.generator.LuaLatexGenerator;
import org.scan2tex.model.BookIr;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import java.nio.file.Path;

/**
 * {@code generate}: renders the LuaLaTeX project from the (patched) IR.
 */
@Command(name = "generate", mixinStandardHelpOptions = true, description = "Stage 4: generate the LuaLaTeX project from book-ir.json.")
public class GenerateCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @Option(names = {"-i", "--ir"}, description = "IR file path (default: <workdir>/book-ir.json)")
    private Path irFile;

    @Option(names = {"-o", "--out"}, description = "Output directory (default: <workdir>/latex)")
    private Path outDir;

    @Override
    public void run() {
        Path irPath = irFile != null ? irFile.toAbsolutePath() : parent.resolveWorkdir().resolve("book-ir.json");
        Path cfgPath = parent.resolveConfigFile();
        Path out = outDir != null ? outDir.toAbsolutePath() : parent.resolveWorkdir().resolve("latex");
        try {
            BookIr ir = parent.configIO().readJson(irPath, BookIr.class);
            ProjectConfig cfg = java.nio.file.Files.exists(cfgPath)
                    ? parent.configIO().readYaml(cfgPath, ProjectConfig.class)
                    : new ProjectConfig();
            LuaLatexGenerator generator =
                    new LuaLatexGenerator(out, cfg.getFonts(), cfg.isPerPageFiles());
            Path main = generator.generate(ir);
            System.out.println("Generated LuaLaTeX project: " + main);
        } catch (Exception e) {
            System.err.println("generate failed: " + AnalyzeCommand.rootMessage(e));
            throw new IllegalStateException(e);
        }
    }
}