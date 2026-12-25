/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.opensymphony.module.sitemesh.Config;
import com.opensymphony.module.sitemesh.Decorator;
import com.opensymphony.module.sitemesh.Page;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Class ResourceDecoratorMapperTest.
 */
class ResourceDecoratorMapperTest {
    /** The directory. */
    @TempDir
    Path directory;

    /** The fallback. */
    private final Decorator fallback = new DefaultDecorator("base", "/decorator.jsp", null);
    /** The parent. */
    private final AbstractDecoratorMapper parent = new AbstractDecoratorMapper() {
        @Override
        public Decorator getDecorator(HttpServletRequest request, Page page) {
            return fallback;
        }

        @Override
        public Decorator getNamedDecorator(HttpServletRequest request, String name) {
            return null;
        }
    };
    /** The headers. */
    private final Map<String, String> headers = new HashMap<>();
    /** The servlet path. */
    private String servletPath = "/public/page";
    /** The role. */
    private String role;
    /** The request. */
    private final HttpServletRequest request = proxy(HttpServletRequest.class, (object, method, args) -> {
        switch (method.getName()) {
            case "getHeader":
                return headers.get(args[0]);
            case "getServletPath":
                return servletPath;
            case "getPathInfo":
                return null;
            case "getRequestURI":
                return "/public/page";
            case "isUserInRole":
                return args[0].equals(role);
            default:
                throw new UnsupportedOperationException(method.getName());
        }
    });

    /**
     * Instantiates a new resource decorator mapper test.
     */
    ResourceDecoratorMapperTest() {
    }

    /**
     * Selects existing agent and language variants.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void selectsExistingAgentAndLanguageVariants() throws Exception {
        Files.createFile(directory.resolve("decorator-ie.jsp"));
        Files.createFile(directory.resolve("decorator-en.jsp"));
        Config config = config();
        Properties options = new Properties();
        options.setProperty("match.MSIE", "ie");
        options.setProperty("match.en", "en");
        AgentDecoratorMapper agent = new AgentDecoratorMapper();
        LanguageDecoratorMapper language = new LanguageDecoratorMapper();
        agent.init(config, options, parent);
        language.init(config, options, parent);
        assertSame(fallback, agent.getDecorator(request, null));
        assertSame(fallback, language.getDecorator(request, null));
        headers.put("User-Agent", "MSIE 10");
        headers.put("Accept-Language", "en-gb,en;q=0.8");
        Decorator selected = agent.getDecorator(request, null);
        assertEquals("/decorator-ie.jsp", selected.getPage());
        assertEquals("base", selected.getName());
        assertNull(selected.getInitParameter("missing"));
        assertEquals("/decorator-en.jsp", language.getDecorator(request, null).getPage());
        headers.put("User-Agent", "unknown");
        headers.put("Accept-Language", "fr");
        assertSame(fallback, agent.getDecorator(request, null));
        assertSame(fallback, language.getDecorator(request, null));
        headers.put("Accept-Language", "");
        // A short header is currently unsupported by the language mapper.
        org.junit.jupiter.api.Assertions.assertThrows(StringIndexOutOfBoundsException.class,
                () -> language.getDecorator(request, null));
    }

    /**
     * Resolves files and caches unavailable resources.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void resolvesFilesAndCachesUnavailableResources() throws Exception {
        Files.createFile(directory.resolve("present.jsp"));
        FileDecoratorMapper mapper = new FileDecoratorMapper();
        mapper.init(config(), new Properties(), parent);
        assertNull(mapper.getNamedDecorator(request, null));
        assertEquals("present.jsp", mapper.getNamedDecorator(request, "present.jsp").getPage());
        assertNull(mapper.getNamedDecorator(request, "missing.jsp"));
        assertNull(mapper.getNamedDecorator(request, "present.jsp"));
    }

    /**
     * Config mapper respects roles and falls back for unknown paths.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void configMapperRespectsRolesAndFallsBackForUnknownPaths() throws Exception {
        Files.writeString(directory.resolve("decorators.xml"),
                "<decorators>" + "<decorator name='public' page='/public.jsp'><pattern>/public/*</pattern></decorator>"
                        + "<decorator name='secure' page='/secure.jsp' role='admin'><pattern>/secure/*</pattern>"
                        + "</decorator></decorators>");
        Properties options = new Properties();
        options.setProperty("config", "decorators.xml");
        ConfigDecoratorMapper mapper = new ConfigDecoratorMapper();
        mapper.init(config(), options, parent);
        assertEquals("public", mapper.getDecorator(request, null).getName());
        servletPath = "/secure/page";
        assertSame(fallback, mapper.getDecorator(request, null));
        role = "admin";
        assertEquals("secure", mapper.getDecorator(request, null).getName());
        servletPath = "/unknown";
        assertSame(fallback, mapper.getDecorator(request, null));
        servletPath = null;
        assertEquals("public", mapper.getDecorator(request, null).getName());
        servletPath = "";
        assertSame(fallback, mapper.getDecorator(request, null));
    }

    /**
     * Config.
     *
     * @return the config
     */
    private Config config() {
        ServletContext context = proxy(ServletContext.class, (object, method, args) -> {
            String path = args == null ? "" : String.valueOf(args[0]).replaceFirst("^/+", "");
            Path file = directory.resolve(path);
            switch (method.getName()) {
                case "getRealPath":
                    return Files.exists(file) ? file.toString() : null;
                case "getResource":
                    return Files.exists(file) ? file.toUri().toURL() : null;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
        FilterConfig filter = proxy(FilterConfig.class, (object, method, args) -> {
            switch (method.getName()) {
                case "getServletContext":
                    return context;
                case "getInitParameter":
                    return null;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
        return new Config(filter);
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
}
