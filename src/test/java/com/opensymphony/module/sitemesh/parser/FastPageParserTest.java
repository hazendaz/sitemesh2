/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringWriter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * The Class FastPageParserTest.
 */
class FastPageParserTest {

    /**
     * Instantiates a new fast page parser test.
     */
    FastPageParserTest() {
    }

    /**
     * Preserves special markup inside named content.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void preservesSpecialMarkupInsideNamedContent() throws IOException {
        String fragment = "text<!-- comment --><![CDATA[<x>]]><script>if (a < b) run();</script><b>bold</b>";
        FastPage page = parse("<html><head><title>One</title><title>Two</title></head><body>" + "<content tag='aside'>"
                + fragment + "</content>tail</body></html>");
        assertEquals("One", page.getTitle());
        assertEquals(fragment, page.getProperty("page.aside"));
        assertEquals("tail", page.getBody());
    }

    /**
     * Handles embedded markup and incomplete tags.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void handlesEmbeddedMarkupAndIncompleteTags() throws IOException {
        FastPage page = parse("<html><head><!-- header --><![CDATA[head]]><script>run()</script></head>"
                + "<body><xml><title>xml</title></xml><xmp><b>literal</b></xmp>"
                + "<!-- body --><![CDATA[body]]><script>go()</script><br/></body></html>");
        assertTrue(page.getHead().contains("<!-- header -->"));
        assertTrue(page.getHead().contains("<![CDATA[head]]>"));
        assertTrue(page.getBody().contains("<xml><title>xml</title></xml>"));
        assertTrue(page.getBody().contains("<xmp><b>literal</b></xmp>"));
        assertTrue(page.getBody().contains("<!-- body -->"));
        assertTrue(page.getBody().contains("<![CDATA[body]]>"));
        assertTrue(page.getBody().contains("<script>go()</script>"));
        assertEquals("text", parse("text").getBody());
        assertEquals("before", parse("before<unfinished").getBody());
    }

    /**
     * Parse.
     *
     * @param html
     *            the html
     *
     * @return the fast page
     *
     * @throws IOException
     *             the io exception
     */
    private FastPage parse(String html) throws IOException {
        return (FastPage) new FastPageParser().parse(html.toCharArray());
    }

    /**
     * Separates document properties and keeps first title.
     *
     * @throws IOException
     *             the io exception
     */
    @Test
    void separatesDocumentPropertiesAndKeepsFirstTitle() throws IOException {
        FastPage page = parse("<!DOCTYPE html><HTML lang='en'><head><title> First </title><title>Second</title>"
                + "<meta name=author content='A B'><meta http-equiv=\"refresh\" content=30>"
                + "<meta charset=utf-8><meta name=missing></head><body class = \"main\" id = 'intro' hidden>"
                + "<parameter name='theme' value='blue'><parameter name=missing><parameter value=unused>"
                + "Hello</body></HTML>");
        assertEquals("First", page.getTitle());
        assertEquals("en", page.getProperty("lang"));
        assertEquals("main", page.getProperty("body.class"));
        assertEquals("intro", page.getProperty("body.id"));
        assertEquals("A B", page.getProperty("meta.author"));
        assertEquals("30", page.getProperty("meta.http-equiv.refresh"));
        assertNull(page.getProperty("meta.missing"));
        assertEquals("blue", page.getProperty("page.theme"));
        assertNull(page.getProperty("page.missing"));
        assertEquals("Hello", page.getBody());
        StringWriter head = new StringWriter();
        page.writeHead(head);
        assertEquals(page.getHead(), head.toString());
        assertTrue(head.toString().contains("<meta name=author content='A B'>"));
    }

    /**
     * Extracts named content without leaking it into body.
     *
     * @param fragment
     *            the fragment
     *
     * @throws IOException
     *             the io exception
     */
    @ParameterizedTest
    @ValueSource(strings = { "plain", "<b>bold</b><br/>", "<!-- a-b -->", "<![CDATA[x] < y]]>",
            "<script>if (x < y) print('script');</script>", "<SCRIPT>var SCRIPT = 1;</SCRIPT>" })
    void extractsNamedContentWithoutLeakingItIntoBody(String fragment) throws IOException {
        FastPage page = parse("<body>before<content tag='aside'>" + fragment
                + "</content>after<content tag=footer>end</content></body>");
        assertEquals(fragment, page.getProperty("page.aside"));
        assertEquals("end", page.getProperty("page.footer"));
        StringWriter body = new StringWriter();
        page.writeBody(body);
        assertEquals("beforeafter", body.toString());
    }

    /**
     * Preserves embedded markup in body.
     *
     * @param fragment
     *            the fragment
     *
     * @throws IOException
     *             the io exception
     */
    @ParameterizedTest
    @ValueSource(strings = { "<xml><title>nested</title></xml>", "<xmp><title>nested</title></xmp>",
            "<!-- <title>ignored</title> -->", "<![CDATA[<title>ignored</title>]]>",
            "<script>var text = '<title>ignored</title>';</script>", "<meta name='a' content='b'>" })
    void preservesEmbeddedMarkupInBody(String fragment) throws IOException {
        FastPage page = parse("<body>" + fragment + "</body>");
        assertEquals(fragment, page.getBody());
        assertEquals("", page.getTitle());
    }

    /**
     * Recognizes frames.
     *
     * @param markup
     *            the markup
     *
     * @throws IOException
     *             the io exception
     */
    @ParameterizedTest
    @ValueSource(strings = { "<frameset><frame src='a'></frameset>", "<frame src='b'/>" })
    void recognizesFrames(String markup) throws IOException {
        assertTrue(parse("<html>" + markup + "</html>").isFrameSet());
    }

    /**
     * Tolerates incomplete and unusual attributes.
     *
     * @param attributes
     *            the attributes
     *
     * @throws IOException
     *             the io exception
     */
    @ParameterizedTest
    @ValueSource(strings = { "disabled", "empty=''", "id=", "id=  ", "id= unquoted", "'broken", "\"broken",
            "id='broken", "id=\"broken", "'id'='value'", "\"id\"=\"value\"", "id  ", "id  =  \"value\"  " })
    void toleratesIncompleteAndUnusualAttributes(String attributes) throws IOException {
        FastPage page = parse("<body class=valid " + attributes + ">still here</body>");
        assertEquals("valid", page.getProperty("body.class"));
        assertEquals("still here", page.getBody());
    }
}
