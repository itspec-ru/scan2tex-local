package org.scan2tex.cli;

import org.scan2tex.model.BookIr;
import org.scan2tex.model.Page;
import org.scan2tex.source.DocumentSource;
import org.scan2tex.source.PdfDocumentSource;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * {@code extract}: renders every page of the source document to a raster
 * image and writes the initial {@code book-ir.json} with page geometry.
 */
@Command(name = "extract", mixinStandardHelpOptions = true, description = "Stage 1: rasterize pages and create book-ir.json skeleton.")
public class ExtractCommand implements Runnable {

    @ParentCommand
    private Scan2TexCli parent;

    @Option(names = {"-s", "--source"}, required = true,
            description = "Source document path (PDF for now).")
    private String source;

    @Option(names = {"-o", "--output"}, description = "IR file path (default: <workdir>/book-ir.json)")
    private Path outputFile;

    @Option(names = {"--dpi"}, defaultValue = "300", description = "Rasterization DPI.")
    private int dpi;

    @Option(names = {"--pages"}, description = "Page range to process, e.g. '5', '5-12', '-10', '20-'. 1-based, inclusive.")
    private String pages;

    @Override
    public void run() {
        Path workdir = parent.resolveWorkdir();
        Path irPath = outputFile != null ? outputFile.toAbsolutePath() : workdir.resolve("book-ir.json");
        Path rasterDir = workdir.resolve("images");

        BookIr ir = new BookIr();
        try (DocumentSource doc = openSource(Paths.get(source))) {
            int total = doc.pageCount();
            int[] range = PageRange.parse(pages, total);
            System.out.println("Source: " + doc.name() + ", pages: " + total
                    + (range != null ? ", processing " + range[0] + "-" + range[1] : ""));
            int from = range != null ? range[0] : 1;
            int to = range != null ? range[1] : total;
            for (int i = from; i <= to; i++) {
                Path target = rasterDir.resolve(String.format("page-%04d.png", i));
                Page page = doc.readPage(i, target, dpi);
                ir.getPages().add(page);
                System.out.printf("  page %d/%d -> %s%n", i, total, target);
            }
            parent.configIO().writeJson(irPath, ir);
            System.out.println("Wrote " + irPath);
        } catch (Exception e) {
            System.err.println("extract failed: " + AnalyzeCommand.rootMessage(e));
            throw new IllegalStateException(e);
        }
    }

    static DocumentSource openSource(Path path) {
        // Factory point: switch on file extension to add DjVu/TIFF/image-folder sources.
        String name = path.getFileName().toString().toLowerCase();
        if (name.endsWith(".pdf")) {
            return new PdfDocumentSource(path);
        }
        throw new UnsupportedOperationException("Unsupported source type: " + path);
    }
}