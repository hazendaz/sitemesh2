/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.velocity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.opensymphony.module.sitemesh.Decorator;
import com.opensymphony.module.sitemesh.HTMLPage;
import com.opensymphony.module.sitemesh.Page;
import com.opensymphony.module.sitemesh.RequestConstants;
import com.opensymphony.module.sitemesh.factory.BaseFactory;
import com.opensymphony.module.sitemesh.mapper.AbstractDecoratorMapper;
import com.opensymphony.module.sitemesh.mapper.DefaultDecorator;
import com.opensymphony.module.sitemesh.parser.FastPageParser;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Map;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.junit.jupiter.api.Test;

/**
 * The Class VelocityDecoratorServletTest.
 */
class VelocityDecoratorServletTest {
    /** The context. */
    private final VelocityContext context = new VelocityContext();
    /** The response. */
    private final HttpServletResponse response = proxy(HttpServletResponse.class, (object, method, args) -> null);

    /**
     * Instantiates a new velocity decorator servlet test.
     */
    VelocityDecoratorServletTest() {
    }

    /**
     * Direct request uses servlet path and placeholder content.
     */
    @Test
    void directRequestUsesServletPathAndPlaceholderContent() {
        HttpServletRequest request = request(null);
        Template template = new TestServlet(null).handleRequest(request, response, context);
        assertEquals("/preview.vm", template.getName());
        assertEquals("/app", context.get("base"));
        assertSame(request, context.get("req"));
        assertSame(response, context.get("res"));
        assertEquals("Title?", context.get("title"));
        assertEquals("<p>Body?</p>", context.get("body"));
        assertEquals("<!-- head -->", context.get("head"));
    }

    /**
     * Decorated request uses mapped template and parsed content.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void decoratedRequestUsesMappedTemplateAndParsedContent() throws Exception {
        String html = "<html><head><title>News</title><style>p{color:red}</style></head><body>Story</body></html>";
        HTMLPage page = (HTMLPage) new FastPageParser().parse(html.toCharArray());
        HttpServletRequest request = request(page);
        ServletContext application = proxy(ServletContext.class, (object, method, args) -> {
            if ("getAttribute".equals(method.getName()) && "sitemesh.factory".equals(args[0])) {
                return new TestFactory(request, page);
            }
            return null;
        });
        ServletConfig config = proxy(ServletConfig.class,
                (object, method, args) -> "getServletContext".equals(method.getName()) ? application : null);
        Template template = new TestServlet(config).handleRequest(request, response, context);
        assertEquals("/layout.vm", template.getName());
        assertSame(page, context.get("page"));
        assertEquals("News", context.get("title"));
        assertEquals("<style>p{color:red}</style>", context.get("head"));
        assertEquals("Story", context.get("body"));
    }

    /**
     * Request.
     *
     * @param page
     *            the page
     *
     * @return the http servlet request
     */
    private static HttpServletRequest request(HTMLPage page) {
        return proxy(HttpServletRequest.class, (object, method, args) -> {
            switch (method.getName()) {
                case "getAttribute":
                    assertEquals(RequestConstants.PAGE, args[0]);
                    return page;
                case "getContextPath":
                    return "/app";
                case "getServletPath":
                    return "/preview.vm";
                default:
                    return null;
            }
        });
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
     * The Class TestFactory.
     */
    private static final class TestFactory extends BaseFactory {
        /**
         * Instantiates a new test factory.
         *
         * @param request
         *            the request
         * @param page
         *            the page
         */
        TestFactory(HttpServletRequest request, Page page) {
            super(null);
            decoratorMapper = new AbstractDecoratorMapper() {
                @Override
                public Decorator getDecorator(HttpServletRequest candidate, Page content) {
                    assertSame(request, candidate);
                    assertSame(page, content);
                    return new DefaultDecorator("layout", "/layout.vm", Map.of());
                }
            };
        }

        @Override
        public void refresh() {
            // The mapping is fixed for this request.
        }
    }

    /**
     * The Class TestServlet.
     */
    private static final class TestServlet extends VelocityDecoratorServlet {
        /** The serial version uid. */
        private static final long serialVersionUID = 1L;
        /** The config. */
        private final transient ServletConfig config;

        /**
         * Instantiates a new test servlet.
         *
         * @param config
         *            the config
         */
        TestServlet(ServletConfig config) {
            this.config = config;
        }

        @Override
        public ServletConfig getServletConfig() {
            return config;
        }

        @Override
        protected Template getTemplate(String name) {
            Template template = new Template();
            template.setName(name);
            return template;
        }
    }
}
