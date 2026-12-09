package org.scan2tex.analyzer;

import org.scan2tex.model.BoundingBox;
import org.scan2tex.model.FontInfo;
import org.scan2tex.model.FontStyle;
import org.scan2tex.model.Page;
import org.scan2tex.model.TextBlock;
import org.scan2tex.model.TextLine;
import org.scan2tex.model.TextWord;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.Word;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Tesseract-backed page analyzer: fills {@link Page#getElements()} with text
 * blocks recognized by Tesseract from the page raster image. Word boxes come
 * from Tesseract's word segmentation; lines are regrouped by vertical
 * position.
 */
public class TesseractPageAnalyzer implements PageAnalyzer {

    private final String language;
    private int dpi = 300;

    public TesseractPageAnalyzer() {
        this("rus+eng");
    }

    public TesseractPageAnalyzer(String language) {
        this.language = language;
    }

    public void setDpi(int dpi) {
        this.dpi = dpi > 0 ? dpi : 300;
    }

    private int dpi() {
        return dpi;
    }

    @Override
    public String name() {
        return "tesseract(" + language + ")";
    }

    @Override
    public void analyze(Page page) {
        File raster = page.getRasterPath() != null ? new File(page.getRasterPath()) : null;
        if (raster == null || !raster.isFile()) {
            return; // no raster staged for this page; leave elements empty
        }
        try {
            ITesseract tesseract = new Tesseract();
            String override = System.getenv("SCAN2TEX_TESSDATA");
            if (override == null || override.isBlank()) {
                override = System.getenv("TESSDATA_PREFIX");
            }
            if (override != null && !override.isBlank()) {
                tesseract.setDatapath(override);
            }
            tesseract.setLanguage(language);
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(raster);
            if (image == null) {
                throw new IllegalStateException("Cannot read raster image: " + raster);
            }
            // PSM 3 (default segmentation) yields per-word boxes; PSM_AUTO
            // collapses the whole page into a single block, and PSM 6 aborts
            // on some tesseract builds.
            List<Word> words = tesseract.getWords(image, 3);
            page.getElements().addAll(toBlocks(words));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Tesseract failed on " + raster + ": " + e.getMessage(), e);
        }
    }

    /** Groups Tesseract words into lines by vertical position. */
    private List<org.scan2tex.model.PageElement> toBlocks(List<Word> words) {
        List<org.scan2tex.model.PageElement> elements = new ArrayList<>();
        if (words == null || words.isEmpty()) {
            return elements;
        }
        TextBlock block = new TextBlock(0, null,
                new FontInfo("tesseract", FontStyle.REGULAR, 10));
        TextLine currentLine = null;
        double lastBottom = -1;
        for (Word w : words) {
            String text = w.getText();
            if (text == null || text.isBlank()) {
                continue;
            }
            java.awt.Rectangle rect = w.getBoundingBox();
            // Tesseract word boxes are in raster pixels; convert to PDF points
            // using the raster DPI recorded during extract.
            double scale = 72.0 / dpi();
            BoundingBox box = new BoundingBox(rect.x * scale, rect.y * scale,
                    rect.width * scale, rect.height * scale);
            double size = Math.max(rect.height * scale, 1.0);
            // A new line starts when the word sits clearly below the previous one.
            if (currentLine == null || rect.y * scale > lastBottom + Math.max(4.0, 0.5 * size)) {
                currentLine = new TextLine(elements.size() + 1, box, size, FontStyle.REGULAR);
                block.getLines().add(currentLine);
            }
            currentLine.getWords().add(new TextWord(text.trim(), box, size, FontStyle.REGULAR));
            lastBottom = (rect.y + rect.height) * scale;
        }
        elements.add(block);
        return elements;
    }
}