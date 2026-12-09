package org.scan2tex.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Font configuration section of {@code config.yaml}: lets the user override
 * auto-detected fonts. Keys of {@code familyOverrides} are detected family
 * names (case-insensitive lookup performed by the generator); keys of
 * {@code styleOverrides} are {@link org.scan2tex.model.FontStyle} names.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FontConfig {

    /** Main body font (fontspec name), e.g. "Liberation Serif". */
    private String mainFont = "Latin Modern Roman";

    /** Monospace font, e.g. "Latin Modern Mono". */
    private String monoFont = "Latin Modern Mono";

    /** Heading font. */
    private String headingFont;

    /** Sans-serif font (for captions etc.). */
    private String sansFont;

    /** Detected family name -> concrete fontspec font. */
    private Map<String, FontMapping> familyOverrides = new LinkedHashMap<>();

    /** FontStyle name (BOLD, ITALIC, ...) -> concrete fontspec font. */
    private Map<String, FontMapping> styleOverrides = new LinkedHashMap<>();

    public String getMainFont() { return mainFont; }
    public void setMainFont(String mainFont) { this.mainFont = mainFont; }

    public String getMonoFont() { return monoFont; }
    public void setMonoFont(String monoFont) { this.monoFont = monoFont; }

    public String getHeadingFont() { return headingFont; }
    public void setHeadingFont(String headingFont) { this.headingFont = headingFont; }

    public String getSansFont() { return sansFont; }
    public void setSansFont(String sansFont) { this.sansFont = sansFont; }

    public Map<String, FontMapping> getFamilyOverrides() { return familyOverrides; }
    public void setFamilyOverrides(Map<String, FontMapping> familyOverrides) {
        this.familyOverrides = familyOverrides;
    }

    public Map<String, FontMapping> getStyleOverrides() { return styleOverrides; }
    public void setStyleOverrides(Map<String, FontMapping> styleOverrides) {
        this.styleOverrides = styleOverrides;
    }
}