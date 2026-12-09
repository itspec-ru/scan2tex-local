package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Page geometry: physical page size and margins.
 * All lengths are expressed in points (pt, 1pt = 1/72.27 inch), the native
 * TeX unit, so they can be forwarded to LaTeX without conversion.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geometry {

    /** Page text-block width in points (corresponds to LaTeX \textwidth). */
    private double widthPt;

    /** Page text-block height in points. */
    private double heightPt;

    /** Inner (binding) margin in points. */
    private double innerMarginPt;

    /** Outer margin in points. */
    private double outerMarginPt;

    /** Top margin in points. */
    private double topMarginPt;

    /** Bottom margin in points. */
    private double bottomMarginPt;

    public Geometry() {
    }

    public Geometry(double widthPt, double heightPt,
                    double innerMarginPt, double outerMarginPt,
                    double topMarginPt, double bottomMarginPt) {
        this.widthPt = widthPt;
        this.heightPt = heightPt;
        this.innerMarginPt = innerMarginPt;
        this.outerMarginPt = outerMarginPt;
        this.topMarginPt = topMarginPt;
        this.bottomMarginPt = bottomMarginPt;
    }

    public double getWidthPt() { return widthPt; }
    public void setWidthPt(double widthPt) { this.widthPt = widthPt; }

    public double getHeightPt() { return heightPt; }
    public void setHeightPt(double heightPt) { this.heightPt = heightPt; }

    public double getInnerMarginPt() { return innerMarginPt; }
    public void setInnerMarginPt(double innerMarginPt) { this.innerMarginPt = innerMarginPt; }

    public double getOuterMarginPt() { return outerMarginPt; }
    public void setOuterMarginPt(double outerMarginPt) { this.outerMarginPt = outerMarginPt; }

    public double getTopMarginPt() { return topMarginPt; }
    public void setTopMarginPt(double topMarginPt) { this.topMarginPt = topMarginPt; }

    public double getBottomMarginPt() { return bottomMarginPt; }
    public void setBottomMarginPt(double bottomMarginPt) { this.bottomMarginPt = bottomMarginPt; }
}