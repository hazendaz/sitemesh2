/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package com.opensymphony.sitemesh.compatability;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.sitemesh.Content;

import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class Content2HTMLPageTest {
    @Test
    void exposesContentAndConvertsProperties() {
        TestContent content = new TestContent();
        Content2HTMLPage page = new Content2HTMLPage(content, null);
        assertEquals("original", page.getPage());
        assertEquals("body", page.getBody());
        assertEquals("head", page.getHead());
        assertEquals("title", page.getTitle());
        assertNull(page.getRequest());
        page.setRequest(null);
        page.addProperty("number", "42");
        page.addProperty("invalid", "no");
        page.addProperty("blank", " ");
        page.addProperty("yes", "Yes");
        assertEquals(42, page.getIntProperty("number"));
        assertEquals(42L, page.getLongProperty("number"));
        assertEquals(0, page.getIntProperty("invalid"));
        assertEquals(0L, page.getLongProperty("missing"));
        assertTrue(page.getBooleanProperty("yes"));
        assertFalse(page.getBooleanProperty("invalid"));
        assertFalse(page.getBooleanProperty("blank"));
        assertFalse(page.getBooleanProperty("missing"));
        assertTrue(page.isPropertySet("number"));
        assertEquals(4, page.getPropertyKeys().length);
        assertEquals("42", page.getProperties().get("number"));
        assertFalse(page.isFrameSet());
        page.setFrameSet(true);
        assertTrue(page.isFrameSet());
        page.setFrameSet(false);
        assertFalse(page.isFrameSet());
    }

    @Test
    void wrapsWriteFailuresForConvenienceMethods() {
        TestContent content = new TestContent();
        content.fail = true;
        Content2HTMLPage page = new Content2HTMLPage(content, null);
        assertThrows(IllegalStateException.class, page::getPage);
        assertThrows(IllegalStateException.class, page::getBody);
        assertThrows(IllegalStateException.class, page::getHead);
    }

    private static class TestContent implements Content {
        private final Map<String, String> properties = new HashMap<>();
        private boolean fail;

        private void write(Writer writer, String value) throws IOException {
            if (fail) {
                throw new IOException("write failed");
            }
            writer.write(value);
        }

        @Override
        public void writeOriginal(Writer writer) throws IOException {
            write(writer, "original");
        }

        @Override
        public void writeBody(Writer writer) throws IOException {
            write(writer, "body");
        }

        @Override
        public void writeHead(Writer writer) throws IOException {
            write(writer, "head");
        }

        @Override
        public String getTitle() {
            return "title";
        }

        @Override
        public String getProperty(String name) {
            return properties.get(name);
        }

        @Override
        public String[] getPropertyKeys() {
            return properties.keySet().toArray(new String[0]);
        }

        @Override
        public void addProperty(String name, String value) {
            properties.put(name, value);
        }
    }
}
