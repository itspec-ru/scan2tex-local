package org.scan2tex.patch;

import org.scan2tex.model.BookIr;
import org.scan2tex.model.FontStyle;
import org.scan2tex.model.Page;
import org.scan2tex.model.PageElement;
import org.scan2tex.model.TextBlock;
import org.scan2tex.model.TextLine;
import org.scan2tex.model.TextWord;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Applies {@link PatchRule}s from a patch file to the intermediate
 * representation. Rules address text at three levels:
 *
 * <ol>
 *   <li>whole text blocks (when the block has no word-level boxes);</li>
 *   <li>individual lines;</li>
 *   <li>individual words (exact match only, no regex — words are atomic).</li>
 * </ol>
 *
 * <p>Locators narrow a rule to a page (1-based), a block index (0-based
 * within the page) and a font condition (style name, font size range).
 * The engine is deterministic: rules are applied in file order and each
 * application is counted for reporting.
 */
public class PatchEngine {

    /** Result counters of one apply() run. */
    public static class PatchReport {
        private int rulesApplied;
        private int rulesUnused;
        private final List<String> unusedRuleComments = new ArrayList<>();

        public int getRulesApplied() { return rulesApplied; }
        public int getRulesUnused() { return rulesUnused; }
        public List<String> getUnusedRuleComments() { return unusedRuleComments; }
    }

    /**
     * Applies all rules of {@code patches} to {@code ir} in place.
     *
     * @throws PatchApplicationException if a rule is malformed (bad regex,
     *         missing match, inconsistent flags)
     */
    public PatchReport apply(BookIr ir, PatchFile patches) {
        PatchReport report = new PatchReport();
        if (patches == null || patches.getRules() == null) {
            return report;
        }
        for (PatchRule rule : patches.getRules()) {
            validate(rule);
            int appliedHere = applyRule(ir, rule);
            if (appliedHere > 0) {
                report.rulesApplied++;
            } else {
                report.rulesUnused++;
                report.unusedRuleComments.add(rule.getComment() != null
                        ? rule.getComment() : rule.getMatch());
            }
        }
        return report;
    }

    private void validate(PatchRule rule) {
        if (rule.getMatch() == null || rule.getMatch().isEmpty()) {
            throw new PatchApplicationException("Patch rule has empty 'match': " + rule);
        }
        if (rule.isRegex()) {
            try {
                Pattern.compile(rule.getMatch(), compileFlags(rule));
            } catch (PatternSyntaxException e) {
                throw new PatchApplicationException(
                        "Patch rule has invalid regex '" + rule.getMatch() + "': " + e.getDescription(), e);
            }
        }
    }

    private int applyRule(BookIr ir, PatchRule rule) {
        int count = 0;
        for (Page page : ir.getPages()) {
            if (rule.getPage() != null && rule.getPage() > 0 && rule.getPage() != page.getNumber()) {
                continue;
            }
            int blockIdx = -1;
            for (PageElement element : page.getElements()) {
                blockIdx++;
                if (!(element instanceof TextBlock textBlock)) {
                    continue;
                }
                if (rule.getBlock() != null && rule.getBlock() != blockIdx) {
                    continue;
                }
                count += applyRuleToBlock(rule, textBlock);
            }
        }
        return count;
    }

    private int applyRuleToBlock(PatchRule rule, TextBlock block) {
        int count = 0;
        boolean hasWords = block.getLines().stream()
                .anyMatch(l -> l.getWords() != null && !l.getWords().isEmpty());

        if (hasWords) {
            int before = count;
            for (TextLine line : block.getLines()) {
                for (TextWord word : line.getWords()) {
                    if (!textMatches(rule, word.getText())) {
                        continue;
                    }
                    if (!fontMatches(rule, word.getStyle(), word.getFontSizePt())) {
                        continue;
                    }
                    word.setText(replaceText(rule, word.getText()));
                    count++;
                }
            }
            if (count > before) {
                syncBlockText(block);
            }
        } else {
            // Block-level patch: operate on the joined text and per-line text.
            if (fontMatches(rule, block.getFont() != null ? block.getFont().getStyle() : null,
                    block.getFont() != null ? block.getFont().getFontSizePt() : 0)) {
                String patched = applyToTextChain(rule, block.getText());
                if (!patched.equals(block.getText())) {
                    block.setText(patched);
                    count++;
                }
            }
            for (TextLine line : block.getLines()) {
                String patched = applyToTextChain(rule, line.getText());
                if (!patched.equals(line.getText())) {
                    line.setText(patched);
                    count++;
                }
            }
        }
        return count;
    }

    /** Applies the rule to every line of the block, keeping lines in sync. */
    private String applyToTextChain(PatchRule rule, String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        String[] parts = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(textMatches(rule, parts[i]) ? replaceText(rule, parts[i]) : parts[i]);
        }
        return sb.toString();
    }

    /** Keeps {@link TextBlock#getText()} in sync with patched word content. */
    private void syncBlockText(TextBlock block) {
        StringBuilder sb = new StringBuilder();
        for (TextLine line : block.getLines()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(line.getWords().stream()
                    .map(TextWord::getText)
                    .reduce((a, b) -> a + " " + b).orElse(""));
        }
        block.setText(sb.toString());
    }

    private boolean textMatches(PatchRule rule, String text) {
        if (text == null) {
            return false;
        }
        if (rule.isRegex()) {
            return Pattern.compile(rule.getMatch(), compileFlags(rule)).matcher(text).find();
        }
        return text.equals(rule.getMatch());
    }

    private String replaceText(PatchRule rule, String text) {
        if (rule.isRegex()) {
            return Pattern.compile(rule.getMatch(), compileFlags(rule))
                    .matcher(text)
                    .replaceAll(rule.getReplacement() == null ? "" : rule.getReplacement());
        }
        return rule.getReplacement() == null ? "" : rule.getReplacement();
    }

    private boolean fontMatches(PatchRule rule, FontStyle style, Double fontSizePt) {
        if (rule.getStyle() != null && !rule.getStyle().isEmpty()) {
            if (style == null || !style.name().equalsIgnoreCase(rule.getStyle())) {
                return false;
            }
        }
        if (fontSizePt != null && fontSizePt > 0) {
            if (rule.getMinFontSizePt() != null && fontSizePt < rule.getMinFontSizePt()) {
                return false;
            }
            if (rule.getMaxFontSizePt() != null && fontSizePt > rule.getMaxFontSizePt()) {
                return false;
            }
        }
        return true;
    }

    private int compileFlags(PatchRule rule) {
        int flags = 0;
        if (rule.getFlags() == null) {
            return flags;
        }
        for (String f : rule.getFlags()) {
            switch (f == null ? "" : f.trim().toUpperCase()) {
                case "CASE_INSENSITIVE" -> flags |= Pattern.CASE_INSENSITIVE;
                case "MULTILINE" -> flags |= Pattern.MULTILINE;
                case "DOTALL" -> flags |= Pattern.DOTALL;
                case "UNICODE_CASE" -> flags |= Pattern.UNICODE_CASE;
                case "" -> { /* skip */ }
                default -> throw new PatchApplicationException("Unknown regex flag '" + f + "'");
            }
        }
        return flags;
    }
}