package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A single recognized word with a precise bounding box (points) and font info.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TextWord {

    private String text;
    private BoundingBox box;
    private double fontSizePt;
    private FontStyle style = FontStyle.REGULAR;

    public TextWord() {
    }

    public TextWord(String text, BoundingBox box, double fontSizePt, FontStyle style) {
        this.text = text;
        this.box = box;
        this.fontSizePt = fontSizePt;
        this.style = style;
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public BoundingBox getBox() { return box; }
    public void setBox(BoundingBox box) { this.box = box; }

    public double getFontSizePt() { return fontSizePt; }
    public void setFontSizePt(double fontSizePt) { this.fontSizePt = fontSizePt; }

    public FontStyle getStyle() { return style; }
    public void setStyle(FontStyle style) { this.style = style; }
}