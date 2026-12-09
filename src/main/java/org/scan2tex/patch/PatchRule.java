package org.scan2tex.patch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * A single patch rule from {@code patches.yaml} / {@code patches.json}.
 *
 * <p>A rule matches text runs (whole blocks or individual words) whose
 * recognized text satisfies {@code match} (literal exact match or regex) and,
 * if present, the optional locators: page number range, block index, and
 * font condition. Matching rules replace the text with {@code replacement};
 * {@code flags} enables regex options (case-insensitive, DOTALL, ...).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatchRule {

    /** Optional human-readable description (kept in YAML for maintainers). */
    private String comment;

    /** Literal string or regex pattern to match (pattern semantics controlled by {@code regex}). */
    private String match;

    /** Replacement text; supports $1..$n group references when regex=true. */
    private String replacement;

    /** Treat {@link #match} as a regular expression. */
    private boolean regex = false;

    /** Java regex flags applied when regex=true, e.g. ["CASE_INSENSITIVE", "MULTILINE"]. */
    private List<String> flags = new ArrayList<>();

    /** 1-based page number the rule applies to; null/0 = any page. */
    private Integer page;

    /** 0-based index of the text block within the page; null = any block. */
    private Integer block;

    /** Optional font condition: required style name, e.g. "BOLD". */
    private String style;

    /** Optional font condition: minimum font size in pt. */
    private Double minFontSizePt;

    /** Optional font condition: maximum font size in pt. */
    private Double maxFontSizePt;

    public PatchRule() {
    }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getMatch() { return match; }
    public void setMatch(String match) { this.match = match; }

    public String getReplacement() { return replacement; }
    public void setReplacement(String replacement) { this.replacement = replacement; }

    public boolean isRegex() { return regex; }
    public void setRegex(boolean regex) { this.regex = regex; }

    public List<String> getFlags() { return flags; }
    public void setFlags(List<String> flags) { this.flags = flags; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getBlock() { return block; }
    public void setBlock(Integer block) { this.block = block; }

    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }

    public Double getMinFontSizePt() { return minFontSizePt; }
    public void setMinFontSizePt(Double minFontSizePt) { this.minFontSizePt = minFontSizePt; }

    public Double getMaxFontSizePt() { return maxFontSizePt; }
    public void setMaxFontSizePt(Double maxFontSizePt) { this.maxFontSizePt = maxFontSizePt; }
}