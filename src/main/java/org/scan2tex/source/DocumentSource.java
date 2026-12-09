package org.scan2tex.source;

import org.scan2tex.model.Page;
import java.util.List;

/**
 * Abstraction over a scanned document source (PDF, DjVu, TIFF, folder of
 * images, ...). Implementations produce one raster image per page plus
 * page geometry metadata; the extract stage persists them and fills
 * {@link Page#getRasterPath()}.
 *
 * <p>Adding a new format (e.g. DjVu via DjVulib, TIFF via TwelveMonkeys)
 * means implementing this interface only — the pipeline, IR and CLI do not
 * change.
 */
public interface DocumentSource extends AutoCloseable {

    /** Human-readable name of the source (used in logs and IR metadata). */
    String name();

    /** Total number of pages, or -1 if unknown until first read. */
    int pageCount();

    /**
     * Renders page {@code pageNumber} (1-based) to a raster image file at
     * {@code targetPath} with the configured DPI and returns its geometry
     * (size and margins in points).
     */
    Page readPage(int pageNumber, java.nio.file.Path targetPath, int dpi) throws Exception;

    @Override
    void close() throws Exception;
}