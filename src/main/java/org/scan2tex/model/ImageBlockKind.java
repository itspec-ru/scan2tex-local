package org.scan2tex.model;

/**
 * Kind of a non-text region stored in {@link ImageBlock}.
 * Formula and table blocks exist as distinct model kinds already, so a
 * TeX-aware recognizer can specialize them later without changing the IR schema.
 */
public enum ImageBlockKind {
    FIGURE,
    FORMULA,
    TABLE
}