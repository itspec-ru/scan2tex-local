package org.scan2tex.source;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import org.scan2tex.model.Geometry;
import org.scan2tex.model.Page;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * {@link DocumentSource} implementation backed by Apache PDFBox.
 * Renders each PDF page to a color (RGB) raster image at the requested DPI
 * and reports the page geometry in points (PDF user units).
 */
public class PdfDocumentSource implements DocumentSource {

    private final Path pdfPath;
    private PDDocument document;
    private PDFRenderer renderer;

    public PdfDocumentSource(Path pdfPath) {
        this.pdfPath = pdfPath;
    }

    @Override
    public String name() {
        return "pdf:" + pdfPath;
    }

    @Override
    public int pageCount() {
        try {
            openIfNeeded();
            return document.getNumberOfPages();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot open PDF: " + pdfPath, e);
        }
    }

    private synchronized void openIfNeeded() throws Exception {
        if (document == null) {
            document = Loader.loadPDF(pdfPath.toFile());
            renderer = new PDFRenderer(document);
        }
    }

    @Override
    public Page readPage(int pageNumber, Path targetPath, int dpi) throws Exception {
        openIfNeeded();
        int pageIndex = pageNumber - 1;
        if (pageIndex < 0 || pageIndex >= document.getNumberOfPages()) {
            throw new IndexOutOfBoundsException("Page " + pageNumber + " out of range (total "
                    + document.getNumberOfPages() + ")");
        }

        // RGB: scans may contain color (colored headings, drop caps, figures).
        BufferedImage image = renderer.renderImageWithDPI(pageIndex, dpi, ImageType.RGB);
        Files.createDirectories(targetPath.toAbsolutePath().getParent());
        ImageIO.write(image, "png", targetPath.toFile());

        org.apache.pdfbox.pdmodel.PDPage pdfPage = document.getPage(pageIndex);
        double widthPt = pdfPage.getMediaBox().getWidth();
        double heightPt = pdfPage.getMediaBox().getHeight();

        // Without layout analysis margins cannot be measured yet; report the
        // full media box as the page size and zero margins. The analyze stage
        // refines Geometry once text/image bounding boxes are known.
        Geometry geometry = new Geometry(widthPt, heightPt, 0, 0, 0, 0);

        Page page = new Page(pageNumber, geometry);
        page.setRasterPath(targetPath.toString());
        return page;
    }

    @Override
    public void close() throws Exception {
        if (document != null) {
            document.close();
            document = null;
            renderer = null;
        }
    }
}