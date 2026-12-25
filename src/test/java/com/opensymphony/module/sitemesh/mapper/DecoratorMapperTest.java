/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.Decorator;
import com.opensymphony.module.sitemesh.HTMLPage;
import com.opensymphony.module.sitemesh.Page;
import com.opensymphony.module.sitemesh.RequestConstants;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;

/**
 * The Class DecoratorMapperTest.
 */
class DecoratorMapperTest {
    /** The fallback. */
    private final Decorator fallback = new DefaultDecorator("default", "/default.jsp", null);
    /** The parent. */
    private final AbstractDecoratorMapper parent = new AbstractDecoratorMapper() {
        @Override
        public Decorator getDecorator(HttpServletRequest request, Page page) {
            return fallback;
        }

        @Override
        public Decorator getNamedDecorator(HttpServletRequest request, String name) {
            return name == null || "missing".equals(name) ? null
                    : new DefaultDecorator(name, "/" + name + ".jsp", null);
        }
    };

    /**
     * Instantiates a new decorator mapper test.
     */
    DecoratorMapperTest() {
    }

    /**
     * Parameter selection requires confirmation when configured.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void parameterSelectionRequiresConfirmationWhenConfigured() throws Exception {
        ParameterDecoratorMapper mapper = new ParameterDecoratorMapper();
        Properties options = new Properties();
        options.setProperty("decorator.parameter", "theme");
        options.setProperty("parameter.name", "confirm");
        options.setProperty("parameter.value", "yes");
        mapper.init(null, options, parent);
        Request request = new Request();
        request.parameters.put("theme", "dark");
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        request.parameters.put("confirm", "no");
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        request.parameters.put("confirm", "yes");
        assertEquals("dark", mapper.getDecorator(request.proxy, null).getName());
        request.parameters.put("theme", " ");
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        request.parameters.put("theme", "missing");
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        mapper.init(null, new Properties(), parent);
        request.parameters.put("decorator", "light");
        assertEquals("light", mapper.getDecorator(request.proxy, null).getName());
    }

    /**
     * Cookie and session selection fall back when no decorator matches.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void cookieAndSessionSelectionFallBackWhenNoDecoratorMatches() throws Exception {
        CookieDecoratorMapper cookie = new CookieDecoratorMapper();
        assertThrows(InstantiationException.class, () -> cookie.init(null, new Properties(), parent));
        Properties options = new Properties();
        options.setProperty("cookie.name", "theme");
        cookie.init(null, options, parent);
        Request request = new Request();
        assertSame(fallback, cookie.getDecorator(request.proxy, null));
        request.cookies = new Cookie[] { new Cookie("other", "ignored"), new Cookie("theme", "dark") };
        assertEquals("dark", cookie.getDecorator(request.proxy, null).getName());
        request.cookies = new Cookie[] { new Cookie("theme", "missing") };
        assertSame(fallback, cookie.getDecorator(request.proxy, null));

        SessionDecoratorMapper session = new SessionDecoratorMapper();
        session.init(null, new Properties(), parent);
        assertSame(fallback, session.getDecorator(request.proxy, null));
        request.attributes.put("decorator", "light");
        assertEquals("light", session.getDecorator(request.proxy, null).getName());
        request.attributes.put("decorator", "missing");
        assertSame(fallback, session.getDecorator(request.proxy, null));
    }

    /**
     * Robot detection caches both results and honors configuration.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void robotDetectionCachesBothResultsAndHonorsConfiguration() throws Exception {
        RobotDecoratorMapper mapper = new RobotDecoratorMapper();
        Properties options = new Properties();
        mapper.init(null, options, parent);
        Request request = new Request();
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        options.setProperty("decorator", "bot");
        mapper.init(null, options, parent);
        request.headers.put("User-Agent", "googlebot");
        assertEquals("bot", mapper.getDecorator(request.proxy, null).getName());
        assertTrue((Boolean) request.attributes.get(RequestConstants.ROBOT));
        request.headers.put("User-Agent", "Gecko");
        assertEquals("bot", mapper.getDecorator(request.proxy, null).getName());
        request.attributes.clear();
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        assertFalse((Boolean) request.attributes.get(RequestConstants.ROBOT));
        request.headers.put("User-Agent", "googlebot");
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
        request.attributes.clear();
        request.headers.clear();
        request.host = "crawler.google.com";
        assertEquals("bot", mapper.getDecorator(request.proxy, null).getName());
        request.attributes.clear();
        request.host = "127.0.0.1";
        assertSame(fallback, mapper.getDecorator(request.proxy, null));
    }

    /**
     * Robot detection handles browser headers and unresolved hosts.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void robotDetectionHandlesBrowserHeadersAndUnresolvedHosts() throws Exception {
        RobotDecoratorMapper mapper = new RobotDecoratorMapper();
        Properties options = new Properties();
        options.setProperty("decorator", "bot");
        mapper.init(null, options, parent);
        assertSame(fallback, mapper.getDecorator(null, null));
        Request request = new Request();
        for (String browser : new String[] { "MSIE", "Gecko", "Opera", "iCab", "Konqueror", "KMeleon", "4.7",
                "Lynx" }) {
            request.attributes.clear();
            request.headers.put("User-Agent", browser);
            assertSame(fallback, mapper.getDecorator(request.proxy, null));
            assertEquals(false, request.attributes.get(RequestConstants.ROBOT));
        }
        request.headers.put("User-Agent", "x");
        for (String host : new String[] { "", "127.0.0.1", "ordinary.example", null }) {
            request.attributes.clear();
            request.host = host;
            assertSame(fallback, mapper.getDecorator(request.proxy, null));
        }
    }

    /**
     * Operating system and frameset select named decorators.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void operatingSystemAndFramesetSelectNamedDecorators() throws Exception {
        OSDecoratorMapper os = new OSDecoratorMapper();
        Properties options = new Properties();
        options.setProperty("Windows", "win");
        os.init(null, options, parent);
        Request request = new Request();
        assertSame(fallback, os.getDecorator(request.proxy, null));
        request.headers.put("UA-OS", "Windows 11");
        assertEquals("default-win", os.getDecorator(request.proxy, null).getName());
        request.headers.put("UA-OS", "Linux");
        assertSame(fallback, os.getDecorator(request.proxy, null));

        FrameSetDecoratorMapper frames = new FrameSetDecoratorMapper();
        Properties frameOptions = new Properties();
        frameOptions.setProperty("decorator", "frames");
        frames.init(null, frameOptions, parent);
        assertSame(fallback, frames.getDecorator(request.proxy, null));
        HTMLPage page = proxy(HTMLPage.class, (object, method, args) -> {
            if ("isFrameSet".equals(method.getName())) {
                return true;
            }
            throw new UnsupportedOperationException(method.getName());
        });
        assertEquals("frames", frames.getDecorator(request.proxy, page).getName());
    }

    /**
     * Proxy.
     *
     * @param <T>
     *            the t
     * @param type
     *            the type
     * @param handler
     *            the handler
     *
     * @return the t
     */
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler));
    }

    /**
     * The Class Request.
     */
    private static class Request {
        /** The parameters. */
        private final Map<String, String> parameters = new HashMap<>();
        /** The headers. */
        private final Map<String, String> headers = new HashMap<>();
        /** The attributes. */
        private final Map<String, Object> attributes = new HashMap<>();
        /** The cookies. */
        private Cookie[] cookies;
        /** The host. */
        private String host = "127.0.0.1";
        /** The session. */
        private final HttpSession session = proxy(HttpSession.class, (object, method, args) -> {
            switch (method.getName()) {
                case "getAttribute":
                    return attributes.get(args[0]);
                case "setAttribute":
                    attributes.put((String) args[0], args[1]);
                    return null;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
        /** The proxy. */
        private final HttpServletRequest proxy = proxy(HttpServletRequest.class, (object, method, args) -> {
            switch (method.getName()) {
                case "getParameter":
                    return parameters.get(args[0]);
                case "getHeader":
                    return headers.get(args[0]);
                case "getCookies":
                    return cookies;
                case "getSession":
                    return session;
                case "getRemoteHost":
                    return host;
                case "getRequestURI":
                    return "/page";
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });

        /**
         * Instantiates a new request.
         */
        private Request() {
        }
    }
}
