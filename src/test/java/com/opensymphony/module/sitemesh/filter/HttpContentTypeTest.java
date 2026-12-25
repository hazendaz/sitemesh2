/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The Class HttpContentTypeTest.
 */
class HttpContentTypeTest {
    /**
     * Instantiates a new http content type test.
     */
    HttpContentTypeTest() {
    }

    /**
     * Stops unquoted tokens at separators.
     *
     * @param separator
     *            the separator
     */
    @ParameterizedTest
    @ValueSource(chars = { ' ', ';', '(', ')', '[', ']', '<', '>', ':', ',', '=', '?', '@', '"', '\\' })
    void stopsUnquotedTokensAtSeparators(char separator) {
        HttpContentType header = new HttpContentType(
                " text/html" + separator + "extra; charset= UTF-8" + separator + "extra");
        assertEquals("text/html", header.getType());
        assertEquals("UTF-8", header.getEncoding());
    }

    /**
     * Respects quotes and uses last charset.
     */
    @Test
    void respectsQuotesAndUsesLastCharset() {
        HttpContentType header = new HttpContentType("\"text/html\"; charset=ascii; charset=\"utf;8\"; x=y");
        assertEquals("text/html", header.getType());
        assertEquals("utf;8", header.getEncoding());
        assertEquals("UTF-8", new HttpContentType("text/plain; charset=\"UTF-8").getEncoding());
    }

    /**
     * Treats missing values as absent.
     */
    @Test
    void treatsMissingValuesAsAbsent() {
        assertNull(new HttpContentType("   ").getType());
        assertNull(new HttpContentType("text/html").getEncoding());
        assertNull(new HttpContentType("text/html; charset=  ").getEncoding());
    }
}
