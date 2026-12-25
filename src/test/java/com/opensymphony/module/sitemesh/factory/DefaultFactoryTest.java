/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.factory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opensymphony.module.sitemesh.Config;
import com.opensymphony.module.sitemesh.parser.FastPageParser;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;

import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Class DefaultFactoryTest.
 */
class DefaultFactoryTest {
    /** The directory. */
    @TempDir
    Path directory;

    /**
     * Instantiates a new default factory test.
     */
    DefaultFactoryTest() {
    }

    /**
     * Reloads changed file configuration.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void reloadsChangedFileConfiguration() throws Exception {
        Path file = directory.resolve("sitemesh.xml");
        Files.writeString(file, "<sitemesh><page-parsers><parser content-type='text/one' "
                + "class='com.opensymphony.module.sitemesh.parser.FastPageParser'/></page-parsers></sitemesh>");
        long modified = Files.getLastModifiedTime(file).toMillis();
        ServletContext context = proxy(ServletContext.class, (object, method, args) -> {
            if ("getRealPath".equals(method.getName())) {
                return file.toString();
            }
            if ("getInitParameter".equals(method.getName())) {
                return null;
            }
            throw new UnsupportedOperationException(method.getName());
        });
        FilterConfig filter = proxy(FilterConfig.class,
                (object, method, args) -> "getServletContext".equals(method.getName()) ? context : null);
        long interval = DefaultFactory.configCheckMillis;
        try {
            DefaultFactory.configCheckMillis = 0;
            DefaultFactory factory = new DefaultFactory(new Config(filter));
            factory.refresh();
            assertTrue(factory.shouldParsePage("text/one"));
            Files.writeString(file, "<sitemesh><page-parsers><parser content-type='text/two' "
                    + "class='com.opensymphony.module.sitemesh.parser.FastPageParser'/></page-parsers></sitemesh>");
            Files.setLastModifiedTime(file, FileTime.fromMillis(modified + 5000));
            factory.refresh();
            assertFalse(factory.shouldParsePage("text/one"));
            assertTrue(factory.shouldParsePage("text/two"));
        } finally {
            DefaultFactory.configCheckMillis = interval;
        }
    }

    /**
     * Loads parser mappings exclusions and decorator configuration.
     */
    @Test
    void loadsParserMappingsExclusionsAndDecoratorConfiguration() {
        Map<String, String> resources = new HashMap<>();
        resources.put("/WEB-INF/sitemesh.xml", "<sitemesh>" + "<property name='file' value='/excludes.xml'/>"
                + "<page-parsers><parser content-type='text/custom' class='com.opensymphony.module.sitemesh.parser.FastPageParser'/>"
                + "</page-parsers><decorator-mappers>"
                + "<mapper class='com.opensymphony.module.sitemesh.mapper.PrintableDecoratorMapper'>"
                + "<param name='decorator' value='print'/></mapper></decorator-mappers>"
                + "<excludes file='${file}'/></sitemesh>");
        resources.put("/excludes.xml", "<config><excludes><pattern>/private/*</pattern>"
                + "<url-pattern>*.secret</url-pattern></excludes></config>");
        DefaultFactory factory = new DefaultFactory(config(resources, false));
        assertTrue(factory.shouldParsePage("text/custom"));
        assertFalse(factory.shouldParsePage("application/json"));
        assertInstanceOf(FastPageParser.class, factory.getPageParser("text/custom"));
        assertNull(factory.getPageParser("application/json"));
        assertTrue(factory.isPathExcluded("/private/data"));
        assertTrue(factory.isPathExcluded("/data.secret"));
        assertFalse(factory.isPathExcluded("/public/data"));
        assertNotNull(factory.getDecoratorMapper());
        factory.refresh();
        assertTrue(factory.shouldParsePage("text/custom"));
    }

    /**
     * Loads default configuration and reports invalid classes.
     */
    @Test
    void loadsDefaultConfigurationAndReportsInvalidClasses() {
        Map<String, String> defaultResources = new HashMap<>();
        defaultResources.put("/WEB-INF/decorators.xml", "<decorators/>");
        DefaultFactory defaults = new DefaultFactory(config(defaultResources, true));
        assertTrue(defaults.shouldParsePage("text/html"));
        Map<String, String> resources = new HashMap<>();
        resources.put("/WEB-INF/sitemesh.xml", "<sitemesh><page-parsers>"
                + "<parser content-type='text/html' class='missing.Parser'/></page-parsers></sitemesh>");
        assertThrows(FactoryException.class, () -> new DefaultFactory(config(resources, false)));
        resources.put("/WEB-INF/sitemesh.xml", "<sitemesh><page-parsers>"
                + "<parser content-type='text/html' class='java.lang.String'/></page-parsers></sitemesh>");
        assertThrows(FactoryException.class, () -> new DefaultFactory(config(resources, false)));
        resources.put("/WEB-INF/sitemesh.xml", "<wrong/>");
        assertThrows(FactoryException.class, () -> new DefaultFactory(config(resources, false)));
    }

    /**
     * Reports missing exclusions and invalid mappers.
     */
    @Test
    void reportsMissingExclusionsAndInvalidMappers() {
        Map<String, String> resources = new HashMap<>();
        resources.put("/WEB-INF/sitemesh.xml", "<sitemesh><excludes file='/missing.xml'/></sitemesh>");
        assertThrows(IllegalStateException.class, () -> new DefaultFactory(config(resources, false)));
        resources.put("/WEB-INF/sitemesh.xml",
                "<sitemesh><decorator-mappers> " + "<mapper class='missing.Mapper'/></decorator-mappers></sitemesh>");
        assertThrows(FactoryException.class, () -> new DefaultFactory(config(resources, false)));
        resources.put("/WEB-INF/sitemesh.xml",
                "<sitemesh><decorator-mappers> " + "<mapper class='java.lang.String'/></decorator-mappers></sitemesh>");
        assertThrows(FactoryException.class, () -> new DefaultFactory(config(resources, false)));
        resources.put("/WEB-INF/sitemesh.xml", "<sitemesh><page-parsers>"
                + "<parser content-type='text/old' class='legacy.DefaultPageParser'/></page-parsers></sitemesh>");
        DefaultFactory factory = new DefaultFactory(config(resources, false));
        assertFalse(factory.shouldParsePage("text/old"));
    }

    /**
     * Config.
     *
     * @param resources
     *            the resources
     * @param servlet
     *            the servlet
     *
     * @return the config
     */
    private static Config config(Map<String, String> resources, boolean servlet) {
        ServletContext context = proxy(ServletContext.class, (object, method, args) -> {
            switch (method.getName()) {
                case "getInitParameter":
                    return resources.get(args[0]);
                case "getRealPath":
                    return null;
                case "getResourceAsStream":
                    String value = resources.get(args[0]);
                    return value == null ? null : new ByteArrayInputStream(value.getBytes(StandardCharsets.UTF_8));
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        });
        InvocationHandler handler = (object, method, args) -> {
            if ("getServletContext".equals(method.getName())) {
                return context;
            }
            if ("getInitParameter".equals(method.getName())) {
                return null;
            }
            throw new UnsupportedOperationException(method.getName());
        };
        return servlet ? new Config(proxy(ServletConfig.class, handler))
                : new Config(proxy(FilterConfig.class, handler));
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
     * Loads classpath configuration and exclusions.
     */
    @Test
    void loadsClasspathConfigurationAndExclusions() {
        DefaultFactory factory = new DefaultFactory(
                config(Map.of("sitemesh.configfile", "classpath:/test-site.xml"), false));
        assertTrue(factory.isPathExcluded("/internal/page"));
        assertFalse(factory.isPathExcluded("/public/page"));
        assertThrows(IllegalStateException.class,
                () -> new DefaultFactory(config(Map.of("sitemesh.configfile", "classpath:missing.xml"), false)));
    }
}
