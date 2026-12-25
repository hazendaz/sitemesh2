/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.HTMLPage;

import org.junit.jupiter.api.Test;

/**
 * The Class PartialPageParserTest.
 */
class PartialPageParserTest {
    /** The parser. */
    private final PartialPageParser parser = new PartialPageParser();

    /**
     * Instantiates a new partial page parser test.
     */
    PartialPageParserTest() {
    }

    /**
     * Handles attribute forms and incomplete head markup.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void handlesAttributeFormsAndIncompleteHeadMarkup() throws Exception {
        HTMLPage page = (HTMLPage) parser.parse(("<html><head><meta content=hello name=author />"
                + "<meta name='incomplete'><content tag=side>value</content> </head>"
                + "<body hidden class=wide title='a b' data-id=\"x y\">body</body></html>").toCharArray());
        assertEquals("hello", page.getProperty("meta.author"));
        assertEquals("value", page.getProperty("page.side"));
        assertEquals("wide", page.getProperty("body.class"));
        assertEquals("a b", page.getProperty("body.title"));
        assertEquals("x y", page.getProperty("body.data-id"));
        assertEquals("body", page.getBody());
        for (String attributes : new String[] { "flag", "a=", "a='unfinished", "a=\"unfinished", "a=one b=two" }) {
            HTMLPage incomplete = (HTMLPage) parser.parse(("<html><body " + attributes).toCharArray());
            assertEquals("", incomplete.getBody());
        }
        HTMLPage missing = (HTMLPage) parser.parse("<html><head>text".toCharArray());
        assertEquals("", missing.getBody());
    }

    /**
     * Extracts head body and properties.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void extractsHeadBodyAndProperties() throws Exception {
        String html = "<!DOCTYPE html><html><head><title>Example</title>"
                + "<meta name=\"author\" content='Ada'><meta name=unused>"
                + "<content tag='sidebar'>Links</content><script src='app.js'></script></head>"
                + "<body class=\"wide\" id='main'>Hello</body></html>";
        HTMLPage page = (HTMLPage) parser.parse(html.toCharArray());
        assertEquals(html, page.getPage());
        assertEquals("Example", page.getTitle());
        assertEquals("Ada", page.getProperty("meta.author"));
        assertEquals("Links", page.getProperty("page.sidebar"));
        assertEquals("wide", page.getProperty("body.class"));
        assertEquals("main", page.getProperty("body.id"));
        assertEquals("Hello", page.getBody());
        assertTrue(page.getHead().contains("<script"));
        assertFalse(page.getHead().contains("<title>"));
        assertFalse(page.getHead().contains("<content"));
        assertFalse(page.isFrameSet());
        assertThrows(UnsupportedOperationException.class, () -> page.setFrameSet(true));
    }

    /**
     * Handles fragments missing head and unclosed body.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void handlesFragmentsMissingHeadAndUnclosedBody() throws Exception {
        HTMLPage fragment = (HTMLPage) parser.parse("plain text".toCharArray());
        assertEquals("plain text", fragment.getBody());
        assertEquals("", fragment.getHead());
        assertEquals("", fragment.getTitle());
        HTMLPage tagged = (HTMLPage) parser.parse("<p>fragment</p>".toCharArray());
        assertEquals("<p>fragment</p>", tagged.getBody());
        HTMLPage noHead = (HTMLPage) parser.parse("<html><body hidden class=wide>body".toCharArray());
        assertEquals("body", noHead.getBody());
        assertEquals("wide", noHead.getProperty("body.class"));
        HTMLPage noBody = (HTMLPage) parser.parse("<html><head><title>Only</title></head></html>".toCharArray());
        assertEquals("Only", noBody.getTitle());
        assertEquals("", noBody.getBody());
    }

    /**
     * Properties support numeric and boolean conversions.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void propertiesSupportNumericAndBooleanConversions() throws Exception {
        HTMLPage page = (HTMLPage) parser.parse("<html><body>x</body></html>".toCharArray());
        page.addProperty("number", "42");
        page.addProperty("bad", "invalid");
        page.addProperty("yes", "Yes");
        page.addProperty("true", "true");
        page.addProperty("one", "1");
        page.addProperty("empty", " ");
        assertEquals(42, page.getIntProperty("number"));
        assertEquals(42L, page.getLongProperty("number"));
        assertEquals(0, page.getIntProperty("bad"));
        assertEquals(0L, page.getLongProperty("missing"));
        assertTrue(page.getBooleanProperty("yes"));
        assertTrue(page.getBooleanProperty("true"));
        assertTrue(page.getBooleanProperty("one"));
        assertFalse(page.getBooleanProperty("empty"));
        assertFalse(page.getBooleanProperty("bad"));
        assertFalse(page.getBooleanProperty("missing"));
        assertTrue(page.isPropertySet("number"));
        assertTrue(page.getProperties().containsKey("number"));
        assertTrue(java.util.Arrays.asList(page.getPropertyKeys()).contains("number"));
    }

    /**
     * Matches mixed case tags.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void matchesMixedCaseTags() throws Exception {
        String html = "<HTML><Head><TITLE>Example</TITLE></HEAD><BODY>Hello</Body></HTML>";
        HTMLPage page = (HTMLPage) parser.parse(html.toCharArray());
        assertEquals("Example", page.getTitle());
        assertEquals("Hello", page.getBody());
    }
}
