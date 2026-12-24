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
 * Test no problems with redirections, forwards and includes.
 *
 * @author <a href="mailto:joe@truemesh.com">Joe Walnes</a>
 */
public class RedirectTest extends WebTest {

    /**
     * Instantiates a new redirect test.
     */
    public RedirectTest() {
    }

    /**
     * Test redirected page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testRedirectedPage() throws Exception {
        checkPage("/redirect/simple-redirect.jsp");
    }

    /**
     * Test request dispatcher forwarded page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testRequestDispatcherForwardedPage() throws Exception {
        checkPage("/redirect/simple-rdforward.jsp");
    }

    /**
     * Test request dispatcher included page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testRequestDispatcherIncludedPage() throws Exception {
        checkPage("/redirect/simple-rdinclude.jsp");
    }

    /**
     * Test page context forwarded page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testPageContextForwardedPage() throws Exception {
        checkPage("/redirect/simple-forward.jsp");
    }

    /**
     * Test page context included page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testPageContextIncludedPage() throws Exception {
        checkPage("/redirect/simple-include.jsp");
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
        assertEquals("[:: Another page ::]", rs.getTitle(),
                "Unexpected response body: " + rs.getText() + "; status=" + rs.getResponseCode() + "; contentType="
                        + rs.getContentType() + "; contentLength=" + rs.getHeaderField("Content-Length"));
        assertEquals("A different page", doc.getElementById("p1").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Another page", doc.getElementById("header").text());
    }

}
