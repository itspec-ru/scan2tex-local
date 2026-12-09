package org.scan2tex.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * Root of the intermediate representation of a book: the object that is
 * serialized to (and hand-edited from) {@code book-ir.json}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookIr {

    /** Schema version of the IR file, for forward-compatible evolution. */
    private int irVersion = 1;

    /** Title recognized/metadata of the source book. */
    private String title = "";

    /** Author(s), free text. */
    private String author = "";

    /** Language hints for polyglossia, e.g. ["russian", "english"]. */
    private List<String> languages = new ArrayList<>();

    /** Detected default geometry of the book (most common page geometry). */
    private Geometry geometry;

    /** All pages in document order. */
    private List<Page> pages = new ArrayList<>();

    public BookIr() {
    }

    public int getIrVersion() { return irVersion; }
    public void setIrVersion(int irVersion) { this.irVersion = irVersion; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }

    public Geometry getGeometry() { return geometry; }
    public void setGeometry(Geometry geometry) { this.geometry = geometry; }

    public List<Page> getPages() { return pages; }
    public void setPages(List<Page> pages) { this.pages = pages; }
}