package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * A non-text region: illustration, figure, formula or table.
 *
 * <p>On the current stage every non-text element is rendered as an image
 * crop saved under {@code imagePath}. {@code texRepresentation} is kept
 * nullable in the data model already: future analyzers (formula/table
 * recognition) can fill it, and the generator will then emit the TeX code
 * directly instead of the image include.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImageBlock extends PageElement {

    private int order;

    /** Kind discriminator inside the non-text family: FIGURE | FORMULA | TABLE. */
    private ImageBlockKind kind = ImageBlockKind.FIGURE;

    /** Path (relative to the project working dir) of the cropped raster image. */
    private String imagePath;

    /**
     * Nullable TeX representation. Null on the image-rendering stage;
     * populated when a TeX-aware recognizer is connected.
     */
    private String texRepresentation;

    /** Optional caption recognized below/above the region. */
    private String caption;

    public ImageBlock() {
    }

    public ImageBlock(int order, BoundingBox box, ImageBlockKind kind, String imagePath) {
        super(box, null);
        this.order = order;
        this.kind = kind;
        this.imagePath = imagePath;
    }

    public int getOrder() { return order; }
    public void setOrder(int order) { this.order = order; }

    public ImageBlockKind getKind() { return kind; }
    public void setKind(ImageBlockKind kind) { this.kind = kind; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getTexRepresentation() { return texRepresentation; }
    public void setTexRepresentation(String texRepresentation) { this.texRepresentation = texRepresentation; }

    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }

    @Override
    public String renderingHint() {
        return kind.name().toLowerCase();
    }
}