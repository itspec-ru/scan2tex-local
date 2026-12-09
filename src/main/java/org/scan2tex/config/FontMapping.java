package org.scan2tex.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Font mapping entry: maps a detected typeface family (or style key such
 * as "bold"/"italic") onto a concrete system font known to fontspec.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FontMapping {

    /** fontspec feature line, e.g. "Liberation Serif" or "NewTeXText". */
    private String fontspecFont;

    /** Extra fontspec options, e.g. "Scale=0.98". */
    private String options;

    public FontMapping() {
    }

    public FontMapping(String fontspecFont, String options) {
        this.fontspecFont = fontspecFont;
        this.options = options;
    }

    public String getFontspecFont() { return fontspecFont; }
    public void setFontspecFont(String fontspecFont) { this.fontspecFont = fontspecFont; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
}