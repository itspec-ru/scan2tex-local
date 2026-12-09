package org.scan2tex.cli;

import org.scan2tex.analyzer.PageAnalyzer;
import org.scan2tex.analyzer.StubPageAnalyzer;
import org.scan2tex.analyzer.TesseractPageAnalyzer;
import org.scan2tex.config.ConfigIO;
import org.scan2tex.model.BookIr;
import org.scan2tex.model.Page;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@code analyze}: runs the page analyzer (OCR/layout) over every page of
 * the existing {@code book-ir.json} and writes the enriched IR back.
 * The user may hand-edit {@code book-ir.json} between runs.
 */
@Command(name = "analyze", mixinStandardHelpOptions = true, description = "Stage 2: OCR/layout analysis filling page elements in book-ir.json.")
public class AnalyzeCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @Option(names = {"-i", "--ir"}, description = "IR file path (default: <workdir>/book-ir.json)")
    private Path irFile;

    @Option(names = {"-a", "--analyzer"}, description = "Analyzer implementation class (default: stub).")
    private String analyzerClass;

    @Override
    public void run() {
        Path path = irFile != null ? irFile.toAbsolutePath() : parent.resolveWorkdir().resolve("book-ir.json");
        ConfigIO io = parent.configIO();
        try {
            if (!Files.exists(path)) {
                throw new IllegalStateException("IR file not found: " + path
                        + " (run 'extract' first)");
            }
            BookIr ir = io.readJson(path, BookIr.class);
            PageAnalyzer analyzer = createAnalyzer();
            System.out.println("Analyzer: " + analyzer.name());
            for (Page page : ir.getPages()) {
                analyzer.analyze(page);
            }
            io.writeJson(path, ir);
            System.out.println("Analyzed " + ir.getPages().size() + " page(s) -> " + path);
        } catch (Exception e) {
            System.err.println("analyze failed: " + rootMessage(e));
            throw new IllegalStateException(e);
        }
    }

    static String rootMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.toString();
    }

    private PageAnalyzer createAnalyzer() {
        if (analyzerClass == null || analyzerClass.isBlank()
                || analyzerClass.equals("stub")) {
            return new StubPageAnalyzer();
        }
        if (analyzerClass.equals("tesseract")) {
            TesseractPageAnalyzer t = new TesseractPageAnalyzer();
            t.setDpi(parent.rasterDpi());
            return t;
        }
        try {
            Object o = Class.forName(analyzerClass).getDeclaredConstructor().newInstance();
            if (o instanceof PageAnalyzer pa) {
                return pa;
            }
        } catch (ReflectiveOperationException ignored) {
            // fall through to stub
        }
        System.err.println("Warning: analyzer '" + analyzerClass
                + "' not loadable, using stub.");
        return new StubPageAnalyzer();
    }
}