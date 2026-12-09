package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Base type of the polymorphic page-element hierarchy.
 *
 * <p>Elements are serialized into the intermediate representation
 * ({@code book-ir.json}) with a Jackson type discriminator, so a
 * hand-edited IR file can introduce or amend elements explicitly:
 *
 * <pre>
 * { "type": "text", ... }
 * { "type": "image", ... }
 * { "type": "formula", "texRepresentation": "...", ... }
 * { "type": "table", "texRepresentation": "...", ... }
 * </pre>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = TextBlock.class, name = "text"),
        @JsonSubTypes.Type(value = ImageBlock.class, name = "image"),
        @JsonSubTypes.Type(value = FormulaBlock.class, name = "formula"),
        @JsonSubTypes.Type(value = TableBlock.class, name = "table")
})
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class PageElement {

    /** Position of the element on the source page scan, in points. */
    private BoundingBox box;

    /** Optional per-element override of the recognized font (text-like elements). */
    private FontInfo font;

    protected PageElement() {
    }

    protected PageElement(BoundingBox box, FontInfo font) {
        this.box = box;
        this.font = font;
    }

    public BoundingBox getBox() { return box; }
    public void setBox(BoundingBox box) { this.box = box; }

    public FontInfo getFont() { return font; }
    public void setFont(FontInfo font) { this.font = font; }

    /** TeX rendering hint used by the generator (e.g. \textbf, environment name). */
    public abstract String renderingHint();
}