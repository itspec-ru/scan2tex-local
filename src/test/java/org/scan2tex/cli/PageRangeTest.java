package org.scan2tex.cli;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PageRangeTest {

    @Test
    void nullSpecMeansAllPages() {
        assertNull(PageRange.parse(null, 100));
        assertNull(PageRange.parse("", 100));
        assertNull(PageRange.parse("   ", 100));
    }

    @Test
    void singlePage() {
        assertArrayEquals(new int[]{7, 7}, PageRange.parse("7", 100));
    }

    @Test
    void inclusiveRange() {
        assertArrayEquals(new int[]{5, 12}, PageRange.parse("5-12", 100));
    }

    @Test
    void openEndedFromStart() {
        assertArrayEquals(new int[]{1, 10}, PageRange.parse("-10", 100));
    }

    @Test
    void openEndedToEnd() {
        assertArrayEquals(new int[]{20, 100}, PageRange.parse("20-", 100));
    }

    @Test
    void commaSeparatedSpecsAreMerged() {
        assertArrayEquals(new int[]{3, 12}, PageRange.parse("3,5-8,10-12", 100));
        assertArrayEquals(new int[]{1, 3}, PageRange.parse("1,3", 100));
    }

    @Test
    void outOfRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("101", 100));
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("0", 100));
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("5-200", 100));
    }

    @Test
    void reversedRangeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("12-5", 100));
    }

    @Test
    void malformedSpecIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("abc", 100));
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("5-x", 100));
    }

    @Test
    void rangeOnEmptyDocumentIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> PageRange.parse("1", 0));
    }
}