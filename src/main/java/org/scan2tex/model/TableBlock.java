package org.scan2tex.model;

/**
 * Alias for a table block. Tables are stored as image crops on the current
 * stage; {@code texRepresentation} (nullable, inherited) is reserved for a
 * future table recognizer producing LaTeX tabular code.
 */
public class TableBlock extends ImageBlock {

    public TableBlock() {
        setKind(ImageBlockKind.TABLE);
    }

    public TableBlock(int order, BoundingBox box, String imagePath) {
        super(order, box, ImageBlockKind.TABLE, imagePath);
    }
}