package org.scan2tex.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Root of {@code config.yaml}: project-level settings for the pipeline.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectConfig {

    /** Configuration schema version. */
    private int configVersion = 1;

    /** Book title used in the generated main.tex. */
    private String title = "";

    /** Book author(s). */
    private String author = "";

    /** Languages for polyglossia, e.g. ["russian", "english"]. */
    private java.util.List<String> languages = new java.util.ArrayList<>();

    /** Font section. */
    private FontConfig fonts = new FontConfig();

    /** Base font size (кегль) fallback when the analyzer provides none, in pt. */
    private double defaultFontSizePt = 10.0;

    /** Baseline skip multiplier for line spacing reproduction, e.g. 1.2 -> \linespread{1.2}. */
    private double linespread = 1.0;

    /** Emit one .tex file per page under tex/pages/ (true) or per chapter (false). */
    private boolean perPageFiles = true;

    /** DPI used by the extract stage for rasterization. */
    private int rasterDpi = 300;

    public ProjectConfig() {
    }

    public int getConfigVersion() { return configVersion; }
    public void setConfigVersion(int configVersion) { this.configVersion = configVersion; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public java.util.List<String> getLanguages() { return languages; }
    public void setLanguages(java.util.List<String> languages) { this.languages = languages; }

    public FontConfig getFonts() { return fonts; }
    public void setFonts(FontConfig fonts) { this.fonts = fonts; }

    public double getDefaultFontSizePt() { return defaultFontSizePt; }
    public void setDefaultFontSizePt(double defaultFontSizePt) { this.defaultFontSizePt = defaultFontSizePt; }

    public double getLinespread() { return linespread; }
    public void setLinespread(double linespread) { this.linespread = linespread; }

    public boolean isPerPageFiles() { return perPageFiles; }
    public void setPerPageFiles(boolean perPageFiles) { this.perPageFiles = perPageFiles; }

    public int getRasterDpi() { return rasterDpi; }
    public void setRasterDpi(int rasterDpi) { this.rasterDpi = rasterDpi; }
}