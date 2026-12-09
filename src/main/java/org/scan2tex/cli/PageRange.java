package org.scan2tex.cli;

/**
 * Parses a 1-based inclusive page range specification for the extract stage:
 *
 * <ul>
 *   <li>{@code null}/empty — all pages;</li>
 *   <li>{@code "7"} — single page;</li>
 *   <li>{@code "5-12"} — inclusive range;</li>
 *   <li>{@code "-10"} — from the first page to 10;</li>
 *   <li>{@code "20-"} — from 20 to the last page;</li>
 * </ul>
 *
 * Multiple comma-separated specs are merged (useful for sampling pages during
 * font/layout calibration).
 */
public final class PageRange {

    private PageRange() {
    }

    /**
     * Parses {@code spec} against a document of {@code total} pages.
     *
     * @return inclusive {@code [from, to]} bounds, or {@code null} for
     *         "all pages"
     * @throws IllegalArgumentException on malformed or out-of-range specs
     */
    public static int[] parse(String spec, int total) {
        if (spec == null || spec.isBlank()) {
            return null;
        }
        if (total <= 0) {
            throw new IllegalArgumentException("Page range requested but the document has no pages");
        }
        int from = Integer.MAX_VALUE;
        int to = -1;
        for (String part : spec.split(",")) {
            String p = part.trim();
            if (p.isEmpty()) {
                continue;
            }
            int lo, hi;
            int dash = p.indexOf('-');
            if (dash < 0) {
                lo = hi = parsePage(p, total, part);
            } else if (dash == 0) {
                lo = 1;
                hi = parsePage(p.substring(1), total, part);
            } else if (dash == p.length() - 1) {
                lo = parsePage(p.substring(0, dash), total, part);
                hi = total;
            } else {
                lo = parsePage(p.substring(0, dash), total, part);
                hi = parsePage(p.substring(dash + 1), total, part);
            }
            if (lo > hi) {
                throw new IllegalArgumentException("Invalid page range '" + p + "': start > end");
            }
            from = Math.min(from, lo);
            to = Math.max(to, hi);
        }
        if (from > to) {
            throw new IllegalArgumentException("No pages matched '" + spec + "'");
        }
        return new int[]{from, to};
    }

    private static int parsePage(String s, int total, String original) {
        int v;
        try {
            v = Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid page range '" + original + "': not a number '" + s + "'");
        }
        if (v < 1 || v > total) {
            throw new IllegalArgumentException(
                    "Page " + v + " out of range '" + original + "' (document has " + total + " pages)");
        }
        return v;
    }
}