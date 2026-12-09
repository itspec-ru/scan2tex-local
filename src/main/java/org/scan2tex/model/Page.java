package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * One scanned page: physical geometry plus all recognized elements in
 * reading order. The page object is the unit persisted in book-ir.json.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Page {

    /** 1-based page number. */
    private int number;

    /** Page geometry: size and margins, in points. */
    private Geometry geometry;

    /** Path to the full-page raster image produced by the extract stage. */
    private String rasterPath;

    /** All recognized elements (text/image/formula/table), reading order. */
    private List<PageElement> elements = new ArrayList<>();

    public Page() {
    }

    public Page(int number, Geometry geometry) {
        this.number = number;
        this.geometry = geometry;
    }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public Geometry getGeometry() { return geometry; }
    public void setGeometry(Geometry geometry) { this.geometry = geometry; }

    public String getRasterPath() { return rasterPath; }
    public void setRasterPath(String rasterPath) { this.rasterPath = rasterPath; }

    public List<PageElement> getElements() { return elements; }
    public void setElements(List<PageElement> elements) { this.elements = elements; }
}