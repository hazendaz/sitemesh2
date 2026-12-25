/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.html.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;

/**
 * The Class CharArrayTest.
 */
class CharArrayTest {
    /**
     * Instantiates a new char array test.
     */
    CharArrayTest() {
    }

    /**
     * Grows pads and truncates without retaining old characters.
     */
    @Test
    void growsPadsAndTruncatesWithoutRetainingOldCharacters() {
        CharArray chars = new CharArray(1);
        chars.append('A').append("bc").append(new char[] { 'x', 'd', 'x' }, 1, 1);
        chars.append(new CharArray(0).append(new char[] { 'e', 'f' }));
        assertEquals("Abcdef", chars.toString());
        chars.setLength(3);
        chars.setLength(8);
        assertEquals("Abc\0\0\0\0\0", chars.toString());
        chars.setLength(-1);
        assertEquals(0, chars.length());
        chars.append("longer than the initial capacity");
        StringWriter out = new StringWriter();
        chars.writeTo(new PrintWriter(out));
        assertEquals(chars.toString(), out.toString());
        chars.clear();
        assertEquals("", chars.toString());
    }

    /**
     * Compares substrings and offsets.
     */
    @Test
    void comparesSubstringsAndOffsets() {
        CharArray chars = new CharArray(20).append("xHTMLend");
        chars.setSubstr(1, 5);
        assertTrue(chars.compareLowerSubstr("html"));
        assertFalse(chars.compareLowerSubstr("htm"));
        assertFalse(chars.compareLowerSubstr("htmx"));
        assertTrue(chars.compareLower("html", 1));
        assertFalse(chars.compareLower("html", -1));
        assertFalse(chars.compareLower("longer", 5));
        assertFalse(chars.compareLower("other", 1));
        assertEquals("html".hashCode(), chars.substrHashCode());
        assertEquals("html", chars.getLowerSubstr());
        assertEquals("html", chars.substring(1, 5));
    }
}
