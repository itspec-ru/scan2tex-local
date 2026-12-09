package org.scan2tex.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.scan2tex.config.FontConfig;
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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class LuaLatexGeneratorTest {

    @TempDir
    Path outDir;

    private BookIr ir;

    @BeforeEach
    void setUp() {
        ir = new BookIr();
        ir.setTitle("Тестовая книга");
        ir.setAuthor("Автор");
        ir.setLanguages(java.util.List.of("russian", "english"));
        ir.setGeometry(new Geometry(450.0, 690.0, 60, 40, 50, 50));

        Page page = new Page(1, new Geometry(450.0, 690.0, 60, 40, 50, 50));
        TextBlock block = new TextBlock(0, new BoundingBox(10, 10, 200, 30),
                new FontInfo("Times", FontStyle.REGULAR, 10));
        TextLine line = new TextLine(1, new BoundingBox(10, 10, 200, 12), 10.0, FontStyle.REGULAR);
        line.setText("Hello world");
        line.getWords().add(new TextWord("Hello", new BoundingBox(10, 10, 30, 12), 10.0, FontStyle.REGULAR));
        block.getLines().add(line);
        block.setText("Hello world");
        page.getElements().add(block);
        ir.getPages().add(page);
    }

    private String generateMain() throws IOException {
        new LuaLatexGenerator(outDir, new FontConfig(), true).generate(ir);
        return Files.readString(outDir.resolve("main.tex"));
    }

    @Test
    void mainTexHasRequiredPreamble() throws IOException {
        String tex = generateMain();
        assertTrue(tex.contains("\\documentclass"), tex);
        assertTrue(tex.contains("usepackage[paperwidth=450pt,paperheight=690pt"),
                "geometry with page size must be emitted:\n" + tex);
        assertTrue(tex.contains("inner=60pt"), "inner margin must be emitted");
        assertTrue(tex.contains("usepackage{fontspec}"), "fontspec required");
        assertTrue(tex.contains("usepackage{polyglossia}"), "polyglossia required");
        assertTrue(tex.contains("\\setdefaultlanguage{russian}"), "russian language required");
        assertTrue(tex.contains("\\setotherlanguage{english}"), "english other language required");
        assertTrue(tex.contains("\\input{tex/page-1.tex}"), "page file must be included");
    }

    @Test
    void pageFileContainsFontSizeAndEscaping() throws IOException {
        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        // measured font size of the line is reproduced
        assertTrue(page.contains("\\fontsize{10pt}{12pt}\\selectfont"), page);
        // one typeset line per recognized line (the font-size group is closed
        // before \par)
        assertTrue(page.contains("Hello world}\\par"), page);
    }

    @Test
    void texSpecialCharactersAreEscaped() throws IOException {
        TextBlock block = new TextBlock(0, new BoundingBox(0, 0, 100, 10),
                new FontInfo("Times", FontStyle.REGULAR, 10));
        TextLine line = new TextLine(1, new BoundingBox(0, 0, 100, 10), 10.0, FontStyle.REGULAR);
        line.setText("100% $x$ & 100 #_~");
        block.getLines().add(line);
        block.setText(line.getText());
        ir.getPages().get(0).getElements().clear();
        ir.getPages().get(0).getElements().add(block);

        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        assertTrue(page.contains("\\%"), page);
        assertTrue(page.contains("\\$x\\$"), page);
        assertTrue(page.contains("\\&"), page);
        assertTrue(page.contains("\\#"), page);
        assertTrue(page.contains("\\_"), page);
    }

    @Test
    void boldItalicLinesGetTextCommands() throws IOException {
        TextBlock block = new TextBlock(0, new BoundingBox(0, 0, 100, 10),
                new FontInfo("Times", FontStyle.BOLD_ITALIC, 12));
        TextLine line = new TextLine(1, new BoundingBox(0, 0, 100, 10), 12.0, FontStyle.BOLD_ITALIC);
        line.setText("emphasized");
        block.getLines().add(line);
        block.setText("emphasized");
        ir.getPages().get(0).getElements().clear();
        ir.getPages().get(0).getElements().add(block);

        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        assertTrue(page.contains("\\textbf{\\textit{emphasized}}"), page);
        assertTrue(page.contains("\\fontsize{12pt}{14.4pt}"), page);
    }

    @Test
    void imageBlockEmitsIncludeGraphicsWithMeasuredSize() throws IOException {
        ImageBlock img = new ImageBlock(1, new BoundingBox(10, 100, 120.5, 80),
                org.scan2tex.model.ImageBlockKind.FIGURE, "images/page-0001-img-1.png");
        ir.getPages().get(0).getElements().add(img);

        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        assertTrue(page.contains("\\includegraphics[width=120.5pt,height=80pt]{images/page-0001-img-1.png}"), page);
    }

    @Test
    void captionedImageBlockUsesFigureFloat() throws IOException {
        ImageBlock img = new ImageBlock(1, new BoundingBox(10, 100, 120, 80),
                org.scan2tex.model.ImageBlockKind.FIGURE, "images/ill.png");
        img.setCaption("Рис. 1: подпись");
        ir.getPages().get(0).getElements().add(img);

        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        // \caption is only valid inside a float; the generator must wrap it.
        assertTrue(page.contains("\\begin{figure}"), page);
        assertTrue(page.contains("\\caption{Рис. 1: подпись}"), page);
        assertTrue(page.contains("\\end{figure}"), page);
        assertFalse(page.contains("\\begin{center}\n\\includegraphics"), page);
    }

    @Test
    void texRepresentationIsEmittedDirectlyWhenPresent() throws IOException {
        ImageBlock formula = new ImageBlock(2, new BoundingBox(0, 200, 100, 30),
                org.scan2tex.model.ImageBlockKind.FORMULA, "images/f.png");
        formula.setTexRepresentation("\\[ E = mc^2 \\]");
        ir.getPages().get(0).getElements().add(formula);

        generateMain();
        String page = Files.readString(outDir.resolve("tex").resolve("page-1.tex"));
        assertTrue(page.contains("\\[ E = mc^2 \\]"), page);
        assertFalse(page.contains("images/f.png"), "texRepresentation must take precedence over image include");
    }

    @Test
    void chapterModeProducesSingleChapterFile() throws IOException {
        new LuaLatexGenerator(outDir, new FontConfig(), false).generate(ir);
        assertTrue(Files.exists(outDir.resolve("tex").resolve("chapter.tex")));
        assertTrue(Files.exists(outDir.resolve("main.tex")));
        String main = Files.readString(outDir.resolve("main.tex"));
        assertTrue(main.contains("\\input{tex/chapter.tex}"), main);
        assertFalse(Files.exists(outDir.resolve("tex").resolve("page-1.tex")));
    }

    @Test
    void customFontsFromConfigAreUsed() throws IOException {
        FontConfig fonts = new FontConfig();
        fonts.setMainFont("DejaVu Serif");
        fonts.setMonoFont("DejaVu Sans Mono");
        new LuaLatexGenerator(outDir, fonts, true).generate(ir);
        String main = Files.readString(outDir.resolve("main.tex"));
        assertTrue(main.contains("\\setmainfont{DejaVu Serif}"), main);
        assertTrue(main.contains("\\setmonofont{DejaVu Sans Mono}"), main);
    }
}