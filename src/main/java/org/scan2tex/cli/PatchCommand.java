package org.scan2tex.cli;

import org.scan2tex.config.ConfigIO;
import org.scan2tex.model.BookIr;
import org.scan2tex.patch.PatchEngine;
import org.scan2tex.patch.PatchFile;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@code patch}: applies {@code patches.yaml} (or {@code patches.json})
 * rules to the IR in place. Also demonstrates mechanism (a): the user may
 * edit {@code book-ir.json} by hand between stages; the patch step then
 * layers the automatic rules on top.
 */
@Command(name = "patch", mixinStandardHelpOptions = true, description = "Stage 3: apply patches.yaml rules to book-ir.json.")
public class PatchCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @Option(names = {"-i", "--ir"}, description = "IR file path (default: <workdir>/book-ir.json)")
    private Path irFile;

    @Option(names = {"-p", "--patches"}, description = "Patches file (default: <workdir>/patches.yaml, fallback patches.json)")
    private Path patchesFile;

    @Override
    public void run() {
        Path irPath = irFile != null ? irFile.toAbsolutePath() : parent.resolveWorkdir().resolve("book-ir.json");
        Path patchPath = resolvePatchesFile();
        ConfigIO io = parent.configIO();
        try {
            if (!Files.exists(irPath)) {
                throw new IllegalStateException("IR file not found: " + irPath
                        + " (run 'extract' first)");
            }
            BookIr ir = io.readJson(irPath, BookIr.class);
            PatchFile patches = readPatches(io, patchPath);
            PatchEngine engine = new PatchEngine();
            PatchEngine.PatchReport report = engine.apply(ir, patches);
            io.writeJson(irPath, ir);
            System.out.printf("Patch: %d rule(s) applied, %d unused.%n",
                    report.getRulesApplied(), report.getRulesUnused());
            for (String comment : report.getUnusedRuleComments()) {
                System.out.println("  unused rule: " + comment);
            }
        } catch (Exception e) {
            System.err.println("patch failed: " + AnalyzeCommand.rootMessage(e));
            throw new IllegalStateException(e);
        }
    }

    private Path resolvePatchesFile() {
        if (patchesFile != null) {
            return patchesFile.toAbsolutePath();
        }
        Path yaml = parent.resolveWorkdir().resolve("patches.yaml");
        if (Files.exists(yaml)) {
            return yaml;
        }
        Path json = parent.resolveWorkdir().resolve("patches.json");
        if (Files.exists(json)) {
            return json;
        }
        return null;
    }

    static PatchFile readPatches(ConfigIO io, Path path) throws Exception {
        if (path == null || !Files.exists(path)) {
            return new PatchFile();
        }
        String name = path.getFileName().toString().toLowerCase();
        if (name.endsWith(".json")) {
            return io.readJson(path, PatchFile.class);
        }
        return io.readYaml(path, PatchFile.class);
    }
}