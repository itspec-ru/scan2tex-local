package org.scan2tex.cli;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;
import java.util.ArrayList;
import java.util.List;

/**
 * {@code build}: sequential run of the whole pipeline
 * extract -> analyze -> patch -> generate.
 */
@Command(name = "build", mixinStandardHelpOptions = true,
        description = "Run the full pipeline: extract, analyze, patch, generate.")
public class BuildCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @CommandLine.Option(names = {"-s", "--source"}, required = true,
            description = "Source document path (PDF for now).")
    private String source;

    @CommandLine.Option(names = {"--pages"},
            description = "Page range for the extract stage, e.g. '5', '5-12', '-10', '20-', '3,7,9-15'.")
    private String pages;

    @Override
    public void run() {
        String workdir = parent.resolveWorkdir().toString();
        runStage("extract", workdir, source, pages);
        runStage("analyze", workdir, null, null);
        runStage("patch", workdir, null, null);
        runStage("generate", workdir, null, null);
        System.out.println("Build complete.");
    }

    private void runStage(String stage, String workdir, String stageArg, String extra) {
        List<String> args = new ArrayList<>();
        args.add(stage);
        args.add("-w");
        args.add(workdir);
        if (stageArg != null) {
            args.add("-s");
            args.add(stageArg);
        }
        if (extra != null) {
            args.add("--pages");
            args.add(extra);
        }
        int code = new CommandLine(parent).execute(args.toArray(new String[0]));
        if (code != 0) {
            throw new IllegalStateException("Stage '" + stage + "' failed (exit " + code + ")");
        }
    }
}