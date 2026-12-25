/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meterware.httpunit.WebResponse;

import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/**
 * Test that the default welcome pages work ok (i.e. default.jsp).
 */
public class WelcomePageIT extends WebTest {

    /**
     * Instantiates a new welcome page test.
     */
    public WelcomePageIT() {
    }

    /**
     * Test welcome page.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testWelcomePage() throws Exception {
        checkPage("/welcomepage/");
    }

    /**
     * Test welcome page without trailing slash.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testWelcomePageWithoutTrailingSlash() throws Exception {
        checkPage("/welcomepage");
    }

    /**
     * Check page.
     *
     * @param path
     *            the path
     *
     * @throws Exception
     *             the exception
     */
    private void checkPage(String path) throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + path);
        Document doc = getDocument(rs);
        assertEquals("[:: Welcome Page ::]", rs.getTitle());
        assertEquals("Welcome to the page", doc.getElementById("p1").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Welcome Page", doc.getElementById("header").text());
    }

}
