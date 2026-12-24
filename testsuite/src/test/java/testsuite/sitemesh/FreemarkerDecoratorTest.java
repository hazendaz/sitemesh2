/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meterware.httpunit.WebResponse;

import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/**
 * The Class FreemarkerDecoratorTest.
 *
 * @author <a href="mailto:richard.hallier@freesbee.fr">Richard Hallier</a>
 */
public class FreemarkerDecoratorTest extends WebTest {
    /**
     * Instantiates a new freemarker decorator test.
     */
    public FreemarkerDecoratorTest() {
    }

    /**
     * Test freemarker decorated page.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testFreemarkerDecoratedPage() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/freemarker/freemarker.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: Simple Freemarker Page ::]", rs.getTitle());
        assertEquals("Hello Freemarker World", doc.getElementById("p1").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Simple Freemarker Page", doc.getElementById("header").text());
        assertEquals("\u0126\u0118\u0139\u0139\u0150", doc.getElementById("i18n").text());
    }
}
