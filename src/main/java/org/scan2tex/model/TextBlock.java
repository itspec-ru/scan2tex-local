package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.ArrayList;
import java.util.List;

/**
 * A block of recognized text: a sequence of lines, each line a sequence of
 * words with precise bounding boxes, font size and style. The generator can
 * either reproduce line breaks literally (verbatim mode) or re-flow the text
 * as a LaTeX paragraph.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TextBlock extends PageElement {

    /** Logical reading order index within the page. */
    private int order;

    @JsonPropertyDescription("Recognized text lines with per-line bounding boxes.")
    private List<TextLine> lines = new ArrayList<>();

    /** Raw text of the block, lines joined by '\n'. Maintained by the analyzer. */
    private String text = "";

    /** True if the block was detected as a heading (used to select the heading font). */
    private boolean heading;

    public TextBlock() {
    }

    public TextBlock(int order, BoundingBox box, FontInfo font) {
        super(box, font);
        this.order = order;
    }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }

    public List<TextLine> getLines() { return lines; }
    public void setLines(List<TextLine> lines) { this.lines = lines; }

    public String getText() {
        if (text != null && !text.isEmpty()) {
            // Explicitly set text (hand-edited IR or manual override) wins.
            return text;
        }
        if (lines != null && !lines.isEmpty()) {
            // Derived view: words are the source of truth for text content.
            StringBuilder sb = new StringBuilder();
            for (TextLine line : lines) {
                if (sb.length() > 0) {
                    sb.append('\n');
                }
                sb.append(line.getText());
            }
            return sb.toString();
        }
        return text == null ? "" : text;
    }

    public void setText(String text) { this.text = text; }

    public boolean isHeading() { return heading; }
    public void setHeading(boolean heading) { this.heading = heading; }

    @Override
    public String renderingHint() {
        return heading ? "heading" : "paragraph";
    }
}