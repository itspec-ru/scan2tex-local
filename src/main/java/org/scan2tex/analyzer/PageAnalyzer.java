package org.scan2tex.analyzer;

import org.scan2tex.model.Page;

/**
 * Page analysis (OCR + layout recognition) abstraction.
 *
 * <p>The base/stub implementation ({@link StubPageAnalyzer}) produces empty
 * element lists so the pipeline is runnable end-to-end. A production
 * implementation wraps Tesseract/Tess4J: it fills {@link Page#getElements()}
 * with {@link org.scan2tex.model.TextBlock} (words with bounding boxes,
 * font size and style) and non-text {@link org.scan2tex.model.ImageBlock}
 * regions (figures, formulas, tables).
 */
public interface PageAnalyzer {

    /** Name of the analyzer implementation (logged and stored in the IR). */
    String name();

    /**
     * Analyzes the rendered page raster in place: fills page elements with
     * recognized text blocks and non-text regions.
     *
     * @param page page previously produced by a {@link org.scan2tex.source.DocumentSource}
     */
    void analyze(Page page) throws Exception;
}