/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package com.opensymphony.module.sitemesh.tapestry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.opensymphony.module.sitemesh.HTMLPage;
import com.opensymphony.module.sitemesh.RequestConstants;
import com.opensymphony.module.sitemesh.parser.FastPageParser;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;

import javax.servlet.http.HttpServletRequest;

import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.markup.AsciiMarkupFilter;
import org.apache.tapestry.markup.MarkupWriterImpl;
import org.apache.tapestry.request.RequestContext;
import org.junit.jupiter.api.Test;

/**
 * The Class TapestryComponentsTest.
 */
class TapestryComponentsTest {
    /**
     * Instantiates a new tapestry components test.
     */
    TapestryComponentsTest() {
    }

    /**
     * Renders head as unescaped markup.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void rendersHeadAsUnescapedMarkup() throws Exception {
        String head = "<style>p > a { color: red }</style>";
        String html = "<html><head>" + head + "</head><body>Text</body></html>";
        IRequestCycle cycle = requestCycle((HTMLPage) new FastPageParser().parse(html.toCharArray()));
        StringWriter output = new StringWriter();
        try (PrintWriter writer = new PrintWriter(output)) {
            Util.getHeadRenderer(cycle).render(new MarkupWriterImpl("text/html", writer, new AsciiMarkupFilter()),
                    cycle);
        }
        assertEquals(head, output.toString());
    }

    /**
     * Reads title and property from request page.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void readsTitleAndPropertyFromRequestPage() throws Exception {
        checkComponents("<title>News</title>", "featured", "News", "featured");
    }

    /**
     * Uses defaults for missing title and blank property.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void usesDefaultsForMissingTitleAndBlankProperty() throws Exception {
        checkComponents("", "   ", "Default title", "Default section");
    }

    /**
     * Check components.
     *
     * @param titleMarkup
     *            the title markup
     * @param section
     *            the section
     * @param expectedTitle
     *            the expected title
     * @param expectedSection
     *            the expected section
     *
     * @throws Exception
     *             the exception
     */
    private static void checkComponents(String titleMarkup, String section, String expectedTitle,
            String expectedSection) throws Exception {
        String html = "<html><head>" + titleMarkup + "</head><body>Text</body></html>";
        HTMLPage page = (HTMLPage) new FastPageParser().parse(html.toCharArray());
        page.addProperty("section", section);
        IRequestCycle cycle = requestCycle(page);
        IPage container = stub(IPage.class, "getRequestCycle", cycle);
        Title title = new Title() {
            @Override
            public String getDefault() {
                return "Default title";
            }
        };
        Property property = new Property() {
            @Override
            public String getProperty() {
                return "section";
            }

            @Override
            public String getDefault() {
                return "Default section";
            }
        };
        title.setPage(container);
        property.setPage(container);
        assertSame(page, title.getSiteMeshPage());
        assertEquals(page.getTitle(), Util.getTitle(cycle));
        assertEquals(section, Util.getProperty("section", cycle));
        assertEquals(expectedTitle, title.getTitle());
        assertEquals(expectedSection, property.getValue());
    }

    /**
     * Request cycle.
     *
     * @param page
     *            the page
     *
     * @return the i request cycle
     */
    private static IRequestCycle requestCycle(HTMLPage page) {
        HttpServletRequest request = stub(HttpServletRequest.class, "getAttribute", page);
        return stub(IRequestCycle.class, "getRequestContext", new RequestContext(request, null));
    }

    /**
     * Stub.
     *
     * @param <T>
     *            the t
     * @param type
     *            the type
     * @param getter
     *            the getter
     * @param value
     *            the value
     *
     * @return the t
     */
    private static <T> T stub(Class<T> type, String getter, Object value) {
        return type
                .cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, (proxy, method, args) -> {
                    if (getter.equals(method.getName())) {
                        if ("getAttribute".equals(getter)) {
                            assertEquals(RequestConstants.PAGE, args[0]);
                        }
                        return value;
                    }
                    return null;
                }));
    }
}
