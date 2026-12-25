/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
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

class FastPageParserTest {
    private FastPage parse(String html) throws IOException {
        return (FastPage) new FastPageParser().parse(html.toCharArray());
    }

    @Test
    void separatesDocumentPropertiesAndKeepsFirstTitle() throws IOException {
        FastPage page = parse("<!DOCTYPE html><HTML lang='en'><head><title> First </title><title>Second</title>"
                + "<meta name=author content='A B'><meta http-equiv=\"refresh\" content=30>"
                + "<meta charset=utf-8><meta name=missing></head><body class = \"main\" hidden>"
                + "<parameter name='theme' value='blue'><parameter name=missing><parameter value=unused>"
                + "Hello</body></HTML>");
        assertEquals("First", page.getTitle());
        assertEquals("en", page.getProperty("lang"));
        assertEquals("main", page.getProperty("body.class"));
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

    @ParameterizedTest
    @ValueSource(strings = { "<xml><title>nested</title></xml>", "<xmp><title>nested</title></xmp>",
            "<!-- <title>ignored</title> -->", "<![CDATA[<title>ignored</title>]]>",
            "<script>var text = '<title>ignored</title>';</script>", "<meta name='a' content='b'>" })
    void preservesEmbeddedMarkupInBody(String fragment) throws IOException {
        FastPage page = parse("<body>" + fragment + "</body>");
        assertEquals(fragment, page.getBody());
        assertEquals("", page.getTitle());
    }

    @ParameterizedTest
    @ValueSource(strings = { "<frameset><frame src='a'></frameset>", "<frame src='b'/>" })
    void recognizesFrames(String markup) throws IOException {
        assertTrue(parse("<html>" + markup + "</html>").isFrameSet());
    }

    @ParameterizedTest
    @ValueSource(strings = { "disabled", "empty=''", "id=", "id=  ", "id= unquoted", "'broken", "\"broken",
            "id='broken", "id=\"broken", "'id'='value'", "\"id\"=\"value\"", "id  ", "id  =  \"value\"  " })
    void toleratesIncompleteAndUnusualAttributes(String attributes) throws IOException {
        FastPage page = parse("<body class=valid " + attributes + ">still here</body>");
        assertEquals("valid", page.getProperty("body.class"));
        assertEquals("still here", page.getBody());
    }
}
