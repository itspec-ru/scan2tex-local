package org.scan2tex.model;

/**
 * Alias for a formula block. Formulas are stored with the same structure
 * as images ({@link ImageBlock}) on the current stage; this class exists
 * so the polymorphic IR model can carry formula-specific semantics later.
 */
public class FormulaBlock extends ImageBlock {

    public FormulaBlock() {
        setKind(ImageBlockKind.FORMULA);
    }

    public FormulaBlock(int order, BoundingBox box, String imagePath) {
        super(order, box, ImageBlockKind.FORMULA, imagePath);
    }
}