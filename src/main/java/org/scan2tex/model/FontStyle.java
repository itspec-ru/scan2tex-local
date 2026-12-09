package org.scan2tex.model;

/**
 * Detected font style of a text element.
 * Stored as a string in the IR JSON so hand-edits stay readable.
 */
public enum FontStyle {
    REGULAR,
    BOLD,
    ITALIC,
    BOLD_ITALIC,
    SMALL_CAPS,
    MONO
}