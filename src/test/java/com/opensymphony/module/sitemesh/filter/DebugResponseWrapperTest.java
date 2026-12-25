/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/**
 * The Class DebugResponseWrapperTest.
 */
class DebugResponseWrapperTest {
    /**
     * Instantiates a new debug response wrapper test.
     */
    DebugResponseWrapperTest() {
    }

    /**
     * Delegates response operations.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void delegatesResponseOperations() throws Exception {
        List<String> calls = new ArrayList<>();
        PrintWriter writer = new PrintWriter(new StringWriter());
        ServletOutputStream stream = new ServletOutputStream() {
            @Override
            public void write(int value) {
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener listener) {
            }
        };
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(), new Class<?>[] { HttpServletResponse.class },
                (object, method, args) -> {
                    calls.add(method.getName());
                    switch (method.getName()) {
                        case "containsHeader":
                            return true;
                        case "isCommitted":
                            return false;
                        case "encodeRedirectURL":
                            return args[0];
                        case "getBufferSize":
                            return 1024;
                        case "getCharacterEncoding":
                            return "UTF-8";
                        case "getLocale":
                            return Locale.US;
                        case "getWriter":
                            return writer;
                        case "getOutputStream":
                            return stream;
                        default:
                            return null;
                    }
                });
        DebugResponseWrapper wrapper = new DebugResponseWrapper(response);
        wrapper.addCookie(new Cookie("theme", "dark"));
        wrapper.addDateHeader("date", 1);
        wrapper.addHeader("name", "value");
        wrapper.addIntHeader("number", 2);
        wrapper.setDateHeader("date", 3);
        wrapper.setHeader("name", "other");
        wrapper.setIntHeader("number", 4);
        wrapper.setStatus(200);
        wrapper.setBufferSize(1024);
        wrapper.setContentLength(12);
        wrapper.setContentType("text/html");
        wrapper.setLocale(Locale.US);
        assertTrue(wrapper.containsHeader("name"));
        assertEquals("/next", wrapper.encodeRedirectURL("/next"));
        assertEquals(1024, wrapper.getBufferSize());
        assertEquals("UTF-8", wrapper.getCharacterEncoding());
        assertEquals(Locale.US, wrapper.getLocale());
        assertSame(writer, wrapper.getWriter());
        assertSame(stream, wrapper.getOutputStream());
        assertFalse(wrapper.isCommitted());
        wrapper.flushBuffer();
        wrapper.reset();
        wrapper.sendError(404);
        wrapper.sendError(500, "failure");
        wrapper.sendRedirect("/next");
        assertEquals(25, calls.size());
    }
}
