/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.PageParser;
import com.opensymphony.module.sitemesh.PageParserSelector;
import com.opensymphony.module.sitemesh.RequestConstants;
import com.opensymphony.module.sitemesh.SitemeshBuffer;
import com.opensymphony.module.sitemesh.parser.FastPageParser;
import com.opensymphony.sitemesh.ContentProcessor;
import com.opensymphony.sitemesh.webapp.ContentBufferingResponse;
import com.opensymphony.sitemesh.webapp.SiteMeshWebAppContext;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * The Class PageResponseWrapperTest.
 */
class PageResponseWrapperTest {
    /** The headers. */
    private final Map<String, Object> headers = new HashMap<>();
    /** The text. */
    private final StringWriter text = new StringWriter();
    /** The bytes. */
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    /** The stream. */
    private final ServletOutputStream stream = new ServletOutputStream() {
        @Override
        public void write(int value) {
            bytes.write(value);
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setWriteListener(WriteListener listener) {
        }
    };
    /** The response. */
    private final HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
            HttpServletResponse.class.getClassLoader(), new Class<?>[] { HttpServletResponse.class },
            (object, method, args) -> {
                switch (method.getName()) {
                    case "setHeader":
                    case "addHeader":
                        headers.put((String) args[0], args[1]);
                        return null;
                    case "setContentLength":
                    case "setContentLengthLong":
                        headers.put("Content-Length", args[0]);
                        return null;
                    case "getWriter":
                        return new PrintWriter(text);
                    case "getOutputStream":
                        return stream;
                    default:
                        return null;
                }
            });
    /** The selector. */
    private final PageParserSelector selector = new PageParserSelector() {
        @Override
        public boolean shouldParsePage(String contentType) {
            return "text/html".equals(contentType);
        }

        @Override
        public PageParser getPageParser(String contentType) {
            return null;
        }
    };

    /**
     * Instantiates a new page response wrapper test.
     */
    PageResponseWrapperTest() {
    }

    /**
     * Checks that a full reset restores routing to the underlying response.
     *
     * @throws Exception
     *             if response processing fails
     */
    @Test
    void resetDropsCapturedPageAndAllowsNewContentType() throws Exception {
        PageResponseWrapper wrapper = new PageResponseWrapper(response, selector);
        wrapper.setContentType("text/html");
        wrapper.getWriter().write("discarded");
        wrapper.reset();
        assertNull(wrapper.getContents());
        wrapper.setContentType("text/html;charset=UTF-8");
        wrapper.getOutputStream().write("new".getBytes(StandardCharsets.UTF_8));
        SitemeshBuffer content = wrapper.getContents();
        assertEquals("new", new String(content.getCharArray(), 0, content.getBufferLength()));
        wrapper.reset();
        wrapper.getWriter().write("plain");
        assertEquals("plain", text.toString());
    }

    /**
     * Checks that a failed container reset leaves the captured page intact.
     *
     * @throws Exception
     *             if response processing fails
     */
    @Test
    void rejectedResetsLeaveCapturedContentIntact() throws Exception {
        HttpServletResponse committed = new HttpServletResponseWrapper(response) {
            @Override
            public void reset() {
                throw new IllegalStateException();
            }

            @Override
            public void resetBuffer() {
                throw new IllegalStateException();
            }
        };
        PageResponseWrapper wrapper = new PageResponseWrapper(committed, selector);
        wrapper.setContentType("text/html");
        wrapper.getWriter().write("saved");
        assertThrows(IllegalStateException.class, wrapper::resetBuffer);
        assertThrows(IllegalStateException.class, wrapper::reset);
        SitemeshBuffer content = wrapper.getContents();
        assertEquals("saved", new String(content.getCharArray(), 0, content.getBufferLength()));
    }

    /**
     * Checks that existing handles remain usable and the other output mode stays unavailable.
     *
     * @throws Exception
     *             if response processing fails
     */
    @Test
    void resetBufferKeepsStreamAndWriterSelections() throws Exception {
        PageResponseWrapper wrapper = new PageResponseWrapper(response, selector);
        wrapper.setContentType("text/html;charset=UTF-8");
        ServletOutputStream output = wrapper.getOutputStream();
        output.write('a');
        wrapper.resetBuffer();
        assertThrows(IllegalStateException.class, wrapper::getWriter);
        output.write('b');
        SitemeshBuffer content = wrapper.getContents();
        assertEquals("b", new String(content.getCharArray(), 0, content.getBufferLength()));
        wrapper.reset();
        wrapper.setContentType("text/html");
        PrintWriter writer = wrapper.getWriter();
        writer.write("old");
        wrapper.resetBuffer();
        assertThrows(IllegalStateException.class, wrapper::getOutputStream);
        writer.write("new");
        content = wrapper.getContents();
        assertEquals("new", new String(content.getCharArray(), 0, content.getBufferLength()));
    }

    /**
     * Buffers html and resets on forward.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void buffersHtmlAndResetsOnForward() throws Exception {
        PageResponseWrapper wrapper = new PageResponseWrapper(response, selector);
        wrapper.setContentLengthLong(0);
        wrapper.setHeader("Content-Type", "text/html;charset=UTF-8");
        assertNull(headers.get("Content-Length"));
        wrapper.getWriter().write("discarded");
        wrapper.resetBuffer();
        wrapper.getWriter().write("forwarded");
        wrapper.setContentLength(10);
        wrapper.setContentLengthLong(20);
        wrapper.setHeader("content-length", "30");
        wrapper.addHeader("content-length", "40");
        wrapper.addHeader("X-Test", "yes");
        wrapper.flushBuffer();
        SitemeshBuffer content = wrapper.getContents();
        assertEquals("forwarded", new String(content.getCharArray(), 0, content.getBufferLength()));
        assertEquals("yes", headers.get("X-Test"));
        assertNull(headers.get("content-length"));
        assertFalse(wrapper.isUsingStream());
        wrapper.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
        assertNull(wrapper.getContents());
    }

    /**
     * Buffers binary output and passes through other types.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void buffersBinaryOutputAndPassesThroughOtherTypes() throws Exception {
        PageResponseWrapper wrapper = new PageResponseWrapper(response, selector);
        wrapper.setContentType("application/json");
        wrapper.getWriter().write("plain");
        assertEquals("plain", text.toString());
        assertNull(wrapper.getContents());
        wrapper.setContentType("text/html;charset=UTF-8");
        wrapper.getOutputStream().write("café".getBytes(StandardCharsets.UTF_8));
        assertTrue(wrapper.isUsingStream());
        SitemeshBuffer content = wrapper.getContents();
        assertEquals("café", new String(content.getCharArray(), 0, content.getBufferLength()));
        wrapper.sendRedirect("/next");
        assertNull(wrapper.getContents());
    }

    /**
     * Handles errors and response type changes.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void handlesErrorsAndResponseTypeChanges() throws Exception {
        PageResponseWrapper wrapper = new PageResponseWrapper(response, selector);
        assertNull(wrapper.getPage());
        wrapper.setContentType(null);
        wrapper.setContentLength(12);
        wrapper.setHeader("Content-Length", "13");
        wrapper.addHeader("Content-Type", "text/html");
        wrapper.getWriter().write("html");
        wrapper.setContentType("application/json");
        assertNull(wrapper.getContents());
        wrapper.resetBuffer();
        wrapper.sendError(500);
        assertNull(wrapper.getContents());
        PageResponseWrapper second = new PageResponseWrapper(response, selector);
        second.setContentType("text/html");
        second.sendError(400, "bad request");
        assertNull(second.getContents());
    }

    /**
     * Buffer enforces writer and stream exclusivity.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void bufferEnforcesWriterAndStreamExclusivity() throws Exception {
        Buffer writerBuffer = new Buffer(new FastPageParser(), "UTF-8");
        assertEquals(0, writerBuffer.getContents().getBufferLength());
        writerBuffer.getWriter().write("<body>text</body>");
        assertThrows(IllegalStateException.class, writerBuffer::getOutputStream);
        assertEquals("text", writerBuffer.parse().getBody());
        Buffer streamBuffer = new Buffer(new FastPageParser(), "UTF-8");
        streamBuffer.getOutputStream().write("<body>bytes</body>".getBytes(StandardCharsets.UTF_8));
        assertThrows(IllegalStateException.class, streamBuffer::getWriter);
        assertEquals("bytes", streamBuffer.parse().getBody());
    }

    /**
     * Bypasses buffer before first write.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void bypassesBufferBeforeFirstWrite() throws Exception {
        Map<String, Object> attributes = new HashMap<>();
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(), new Class<?>[] { HttpServletRequest.class },
                (object, method, args) -> attributes.get(args[0]));
        PageResponseWrapper wrapper = new PageResponseWrapper(response, request, selector);
        wrapper.setContentType("text/html");
        PrintWriter writer = wrapper.getWriter();
        attributes.put(RequestConstants.DISABLE_BUFFER_AND_DECORATION, Boolean.TRUE);
        writer.write("direct");
        assertEquals("direct", text.toString());
        assertNull(wrapper.getContents());

        attributes.clear();
        wrapper.reset();
        wrapper.setContentType("text/html");
        ServletOutputStream output = wrapper.getOutputStream();
        attributes.put(RequestConstants.DISABLE_BUFFER_AND_DECORATION, Boolean.TRUE);
        output.write('a');
        assertEquals("a", bytes.toString(StandardCharsets.UTF_8));
        assertNull(wrapper.getContents());
    }

    /**
     * Buffers existing html content type.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void buffersExistingHtmlContentType() throws Exception {
        HttpServletResponse html = new HttpServletResponseWrapper(response) {
            @Override
            public String getContentType() {
                return "text/html;charset=UTF-8";
            }
        };
        SiteMeshWebAppContext context = new SiteMeshWebAppContext(null, html, null);
        ContentProcessor processor = (ContentProcessor) Proxy.newProxyInstance(ContentProcessor.class.getClassLoader(),
                new Class<?>[] { ContentProcessor.class }, (object, method, args) -> "text/html".equals(args[0]));
        ContentBufferingResponse wrapper = new ContentBufferingResponse(html, processor, context);
        wrapper.getWriter().write("captured");
        assertEquals("", text.toString());
        assertEquals(html.getContentType(), context.getContentType());
        wrapper.reset();
        assertNull(context.getContentType());
        wrapper.getWriter().write("direct");
        assertEquals("direct", text.toString());
    }
}
