/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.taglib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.opensymphony.module.sitemesh.Page;
import com.opensymphony.module.sitemesh.parser.FastPageParser;
import com.opensymphony.module.sitemesh.taglib.decorator.DivTag;
import com.opensymphony.module.sitemesh.taglib.decorator.PropertyTag;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.Tag;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import org.junit.jupiter.api.Test;

/**
 * The Class DecoratorTagsTest.
 */
class DecoratorTagsTest {
    /**
     * Instantiates a new decorator tags test.
     */
    DecoratorTagsTest() {
    }

    /**
     * Writes properties defaults and complete attributes.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void writesPropertiesDefaultsAndCompleteAttributes() throws Exception {
        Page page = new FastPageParser().parse("<html><body>text</body></html>".toCharArray());
        page.addProperty("body.class", "wide");
        page.addProperty("blank", " ");
        StringWriter output = new StringWriter();
        PropertyTag tag = new PropertyTag() {
            @Override
            protected Page getPage() {
                return page;
            }

            @Override
            protected Writer getOut() {
                return output;
            }
        };
        tag.setProperty("body.class");
        assertEquals(Tag.EVAL_PAGE, tag.doEndTag());
        tag.setWriteEntireProperty("true");
        tag.doEndTag();
        tag.setProperty("blank");
        tag.setDefault("fallback");
        tag.setWriteEntireProperty("no");
        tag.doEndTag();
        tag.setProperty("missing");
        tag.doEndTag();
        assertEquals("wide class=\"wide\"fallbackfallback", output.toString());
    }

    /**
     * Writes div contents and reports write failures.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void writesDivContentsAndReportsWriteFailures() throws Exception {
        Page page = new FastPageParser().parse("body".toCharArray());
        page.addProperty("div.sidebar", "<div>Links</div>");
        StringWriter output = new StringWriter();
        DivTag tag = new DivTag() {
            @Override
            protected Page getPage() {
                return page;
            }

            @Override
            protected Writer getOut() {
                return output;
            }
        };
        tag.setId("sidebar");
        assertEquals("sidebar", tag.getId());
        tag.doEndTag();
        tag.setId("missing");
        tag.doEndTag();
        assertEquals("Links", output.toString());
        DivTag failing = new DivTag() {
            @Override
            protected Page getPage() {
                return page;
            }

            @Override
            protected Writer getOut() {
                return new Writer() {
                    @Override
                    public void write(char[] chars, int offset, int length) throws IOException {
                        throw new IOException("failed");
                    }

                    @Override
                    public void flush() {
                    }

                    @Override
                    public void close() {
                    }
                };
            }
        };
        failing.setId("sidebar");
        assertThrows(JspException.class, failing::doEndTag);
    }
}
