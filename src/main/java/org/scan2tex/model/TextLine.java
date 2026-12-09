package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * One recognized text line: concatenated words with bounding boxes,
 * the measured font size and style.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TextLine {

    /** 1-based line number within the page. */
    private int number;

    /** Line bounding box in points (page coordinates). */
    private BoundingBox box;

    /** Measured dominant font size (кегль) of the line, in points. */
    private double fontSizePt;

    /** Dominated style of the line (bold/italic detection result). */
    private FontStyle style = FontStyle.REGULAR;

    private List<TextWord> words = new ArrayList<>();

    /** Full line text (words joined with a single space). */
    private String text = "";

    public TextLine() {
    }

    public TextLine(int number, BoundingBox box, double fontSizePt, FontStyle style) {
        this.number = number;
        this.box = box;
        this.fontSizePt = fontSizePt;
        this.style = style;
    }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public BoundingBox getBox() { return box; }
    public void setBox(BoundingBox box) { this.box = box; }

    public double getFontSizePt() { return fontSizePt; }
    public void setFontSizePt(double fontSizePt) { this.fontSizePt = fontSizePt; }

    public FontStyle getStyle() { return style; }
    public void setStyle(FontStyle style) { this.style = style; }

    public List<TextWord> getWords() { return words; }
    public void setWords(List<TextWord> words) { this.words = words; }

    public String getText() {
        if (text != null && !text.isEmpty()) {
            // Explicitly set text (hand-edited IR) wins.
            return text;
        }
        if (words != null && !words.isEmpty()) {
            // Derived view: words are the source of truth for line content.
            return words.stream().map(TextWord::getText)
                    .reduce((a, b) -> a + " " + b).orElse("");
        }
        return text == null ? "" : text;
    }

    public void setText(String text) { this.text = text; }
}