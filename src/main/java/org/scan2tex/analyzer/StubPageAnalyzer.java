package org.scan2tex.analyzer;

import org.scan2tex.model.Page;

/**
 * Placeholder analyzer: keeps page geometry and produces an empty element
 * list. Exists so the whole pipeline (extract -> analyze -> patch ->
 * generate) runs before a real OCR backend (Tesseract/Tess4J) is wired in.
 * Replace via {@code config.yaml: analyzer: <class>} or CLI option later.
 */
public class StubPageAnalyzer implements PageAnalyzer {

    @Override
    public String name() {
        return "stub";
    }

    @Override
    public void analyze(Page page) {
        // No-op: recognized elements are added by a real analyzer (Tess4J)
        // or by hand-edits to book-ir.json between stages.
    }
}