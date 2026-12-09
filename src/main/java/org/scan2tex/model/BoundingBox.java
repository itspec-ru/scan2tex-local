package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Axis-aligned bounding box in points, origin at the top-left corner of
 * the page scan (PDF/TeX "from top" convention).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BoundingBox {

    private double x;
    private double y;
    private double width;
    private double height;

    public BoundingBox() {
    }

    public BoundingBox(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }

    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }

    @Override
    public String toString() {
        return String.format("[%.1f,%.1f %.1fx%.1f]", x, y, width, height);
    }
}