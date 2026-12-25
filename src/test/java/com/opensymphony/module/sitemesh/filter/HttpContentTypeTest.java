/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HttpContentTypeTest {
    @ParameterizedTest
    @ValueSource(chars = { ' ', ';', '(', ')', '[', ']', '<', '>', ':', ',', '=', '?', '@', '"', '\\' })
    void stopsUnquotedTokensAtSeparators(char separator) {
        HttpContentType header = new HttpContentType(
                " text/html" + separator + "extra; charset= UTF-8" + separator + "extra");
        assertEquals("text/html", header.getType());
        assertEquals("UTF-8", header.getEncoding());
    }

    @Test
    void respectsQuotesAndUsesLastCharset() {
        HttpContentType header = new HttpContentType("\"text/html\"; charset=ascii; charset=\"utf;8\"; x=y");
        assertEquals("text/html", header.getType());
        assertEquals("utf;8", header.getEncoding());
        assertEquals("UTF-8", new HttpContentType("text/plain; charset=\"UTF-8").getEncoding());
    }

    @Test
    void treatsMissingValuesAsAbsent() {
        assertNull(new HttpContentType("   ").getType());
        assertNull(new HttpContentType("text/html").getEncoding());
        assertNull(new HttpContentType("text/html; charset=  ").getEncoding());
    }
}
