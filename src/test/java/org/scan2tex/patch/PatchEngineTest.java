package org.scan2tex.patch;

import org.junit.jupiter.api.Test;
import org.scan2tex.model.BookIr;
import org.scan2tex.model.BoundingBox;
import org.scan2tex.model.FontInfo;
import org.scan2tex.model.FontStyle;
import org.scan2tex.model.Geometry;
import org.scan2tex.model.ImageBlock;
import org.scan2tex.model.Page;
import org.scan2tex.model.TextBlock;
import org.scan2tex.model.TextLine;
import org.scan2tex.model.TextWord;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PatchEngineTest {

    private final PatchEngine engine = new PatchEngine();

    /** Builds a small IR: 2 pages, each with one text block containing words. */
    private BookIr sampleIr() {
        BookIr ir = new BookIr();
        ir.setGeometry(new Geometry(450, 690, 60, 40, 50, 50));
        ir.getPages().add(pageWithBlock(1,
                word("привет", FontStyle.REGULAR, 10),
                word("мір", FontStyle.REGULAR, 10),
                word("world", FontStyle.BOLD, 12)));
        ir.getPages().add(pageWithBlock(2,
                word("foo", FontStyle.REGULAR, 10),
                word("bar", FontStyle.ITALIC, 9)));
        return ir;
    }

    private TextWord word(String text, FontStyle style, double sizePt) {
        return new TextWord(text, new BoundingBox(0, 0, 50, sizePt), sizePt, style);
    }

    private Page pageWithBlock(int number, TextWord... words) {
        Page page = new Page(number, new Geometry(450, 690, 60, 40, 50, 50));
        TextBlock block = new TextBlock(0, new BoundingBox(10, 10, 200, 40),
                new FontInfo("Times", FontStyle.REGULAR, 10));
        TextLine line = new TextLine(1, new BoundingBox(10, 10, 200, 12), 10, FontStyle.REGULAR);
        for (TextWord w : words) {
            line.getWords().add(w);
        }
        block.getLines().add(line);
        page.getElements().add(block);
        // an image block that must never be touched by text rules
        page.getElements().add(new ImageBlock(1, new BoundingBox(0, 100, 50, 50),
                org.scan2tex.model.ImageBlockKind.FIGURE, "images/x.png"));
        return page;
    }

    private PatchFile patchFile(PatchRule... rules) {
        PatchFile pf = new PatchFile();
        pf.getRules().addAll(List.of(rules));
        return pf;
    }

    private PatchRule exactRule(String match, String replacement) {
        PatchRule r = new PatchRule();
        r.setMatch(match);
        r.setReplacement(replacement);
        return r;
    }

    private String blockText(BookIr ir, int pageIndex) {
        return ir.getPages().get(pageIndex).getElements().stream()
                .filter(e -> e instanceof TextBlock)
                .map(e -> ((TextBlock) e).getText())
                .findFirst().orElse("");
    }

    @Test
    void exactWordMatchReplacesOnlyExactWords() {
        BookIr ir = sampleIr();
        engine.apply(ir, patchFile(exactRule("world", "мир")));
        assertEquals("привет мір мир", blockText(ir, 0));
        // page 2 untouched
        assertEquals("foo bar", blockText(ir, 1));
    }

    @Test
    void pageLocatorRestrictsApplication() {
        BookIr ir = sampleIr();
        PatchRule rule = exactRule("foo", "FOO");
        PatchFile patches = patchFile(rule);

        // wrong page: rule must NOT apply
        rule.setPage(1);
        PatchEngine.PatchReport report = engine.apply(ir, patches);
        assertEquals(0, report.getRulesApplied());
        assertEquals(1, report.getRulesUnused());
        assertEquals("foo bar", blockText(ir, 1));

        // correct page: applies
        rule.setPage(2);
        report = engine.apply(ir, patches);
        assertEquals(1, report.getRulesApplied());
        assertEquals("FOO bar", blockText(ir, 1));
        // page 1 still untouched
        assertEquals("привет мір world", blockText(ir, 0));
    }

    @Test
    void styleConditionFiltersWords() {
        BookIr ir = sampleIr();
        PatchRule rule = exactRule("world", "WORLD");
        PatchFile patches = patchFile(rule);
        rule.setStyle("BOLD");
        engine.apply(ir, patches);
        assertEquals("привет мір WORLD", blockText(ir, 0));

        // style that does not match -> no change
        BookIr ir2 = sampleIr();
        PatchRule rule2 = exactRule("привет", "X");
        PatchFile patches2 = patchFile(rule2);
        rule2.setStyle("BOLD"); // word is REGULAR
        PatchEngine.PatchReport report = engine.apply(ir2, patches2);
        assertEquals(0, report.getRulesApplied());
        assertEquals("привет мір world", blockText(ir2, 0));
    }

    @Test
    void fontSizeConditionFiltersWords() {
        BookIr ir = sampleIr();
        PatchRule rule = exactRule("world", "small");
        PatchFile patches = patchFile(rule);
        rule.setMaxFontSizePt(10.0); // world is 12pt -> should NOT match
        PatchEngine.PatchReport report = engine.apply(ir, patches);
        assertEquals(0, report.getRulesApplied());
        assertEquals("привет мір world", blockText(ir, 0));

        rule.setMaxFontSizePt(12.0);
        report = engine.apply(ir, patches);
        assertEquals(1, report.getRulesApplied());
        assertEquals("привет мір small", blockText(ir, 0));
    }

    @Test
    void regexReplacementWithGroups() {
        BookIr ir = sampleIr();
        PatchRule rule = new PatchRule();
        rule.setMatch("([wWfF][oO]+)");
        rule.setReplacement("[$1]");
        rule.setRegex(true);
        engine.apply(ir, patchFile(rule));
        // page 1: "world" -> "[wo]rld" (group captures "wo"), page 2: "foo" -> "[foo]"
        assertEquals("привет мір [wo]rld", blockText(ir, 0));
        assertEquals("[foo] bar", blockText(ir, 1));
    }

    @Test
    void regexCaseInsensitiveFlag() {
        BookIr ir = sampleIr();
        PatchRule rule = new PatchRule();
        rule.setMatch("FOO");
        rule.setReplacement("bar");
        rule.setRegex(true);
        rule.setFlags(List.of("CASE_INSENSITIVE"));
        engine.apply(ir, patchFile(rule));
        assertEquals("bar bar", blockText(ir, 1));
    }

    @Test
    void invalidRegexThrowsPatchApplicationException() {
        BookIr ir = sampleIr();
        PatchRule rule = new PatchRule();
        rule.setMatch("([unclosed");
        rule.setRegex(true);
        rule.setReplacement("x");
        assertThrows(PatchApplicationException.class, () -> engine.apply(ir, patchFile(rule)));
    }

    @Test
    void emptyMatchThrows() {
        BookIr ir = sampleIr();
        PatchRule rule = new PatchRule();
        rule.setMatch("");
        assertThrows(PatchApplicationException.class, () -> engine.apply(ir, patchFile(rule)));
    }

    @Test
    void blockLevelPatchWhenNoWords() {
        BookIr ir = new BookIr();
        Page page = new Page(1, new Geometry(450, 690, 60, 40, 50, 50));
        TextBlock block = new TextBlock(0, new BoundingBox(0, 0, 100, 20),
                new FontInfo("Times", FontStyle.REGULAR, 10));
        block.setText("old text");
        page.getElements().add(block);
        ir.getPages().add(page);

        PatchEngine.PatchReport report = engine.apply(ir, patchFile(exactRule("old text", "new text")));
        assertEquals(1, report.getRulesApplied());
        assertEquals("new text", block.getText());
    }
}