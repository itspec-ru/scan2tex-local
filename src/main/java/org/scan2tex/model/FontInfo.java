package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Recognized font characteristics of a text run.
 *
 * <p>{@code fontSizePt} is the nominal font size (кегль) in points.
 * {@code familyName} is the detected typeface family; mapping from a
 * detected family onto a concrete system font for {@code fontspec}
 * happens in the config layer (see {@code org.scan2tex.config.FontMapping}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FontInfo {

    private String familyName;
    private FontStyle style = FontStyle.REGULAR;
    private double fontSizePt;

    public FontInfo() {
    }

    public FontInfo(String familyName, FontStyle style, double fontSizePt) {
        this.familyName = familyName;
        this.style = style;
        this.fontSizePt = fontSizePt;
    }

    public String getFamilyName() { return familyName; }
    public void setFamilyName(String familyName) { this.familyName = familyName; }

    public FontStyle getStyle() { return style; }
    public void setStyle(FontStyle style) { this.style = style; }

    public double getFontSizePt() { return fontSizePt; }
    public void setFontSizePt(double fontSizePt) { this.fontSizePt = fontSizePt; }
}