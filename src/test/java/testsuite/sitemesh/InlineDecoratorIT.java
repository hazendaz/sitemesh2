/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meterware.httpunit.WebResponse;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/**
 * The Class InlineDecoratorIT.
 */
public class InlineDecoratorIT extends WebTest {

    /**
     * Instantiates a new inline decorator test.
     */
    public InlineDecoratorIT() {
    }

    /**
     * Test inline content decorated in decorator.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testInlineContentDecoratedInDecorator() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page1.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline1} content 1", rs.getTitle());
        assertEquals("page 1 content", doc.getElementById("bod").selectFirst("p").text());
        assertEquals("Inline internal content 1", doc.getElementById("inline1").text());
        assertEquals("Inline internal content 2", doc.getElementById("inline2").text());
        assertEquals("footer", doc.getElementById("footer").text());
    }

    /**
     * Test jsp included contented decorated in decorator.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testJspIncludedContentedDecoratedInDecorator() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page2.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline2} content 2", rs.getTitle());
        assertEquals("page 2 content", doc.getElementById("bod").selectFirst("p").text());
        assertEquals("Inline external content 1", doc.getElementById("inline1").text());
        assertEquals("panel 2", doc.getElementById("inline2").text());
        assertEquals("footer", doc.getElementById("footer").text());
    }

    /**
     * Test sitemesh included content decorated in decorator.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testSitemeshIncludedContentDecoratedInDecorator() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page3.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline3} content 3", rs.getTitle());
        assertEquals("page 3 content", doc.getElementById("bod").selectFirst("p").text());
        assertEquals("Inline external content 1", doc.getElementById("inline1").text());
        assertEquals("panel 2", doc.getElementById("inline2").text());
        assertEquals("footer", doc.getElementById("footer").text());
    }

    /**
     * Test a page that uses an inline include, and is also decorated itself.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testInlineContentedDecoratedInContent() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page5.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline5} content 5", rs.getTitle());
        assertEquals("page 5 content", doc.getElementById("bod").selectFirst("p").text());
        assertEquals("Inline external content 5", doc.getElementById("inline1").text());
        assertEquals("Some more inline stuff.", doc.getElementById("inline-content").text());
        assertEquals("footer", doc.getElementById("footer").text());
    }

    /**
     * Internationalisation test
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testInlineDecoratorWithInternationalizedCharacters() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page6.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline6} content 6", rs.getTitle());
        assertEquals("page 6 content", doc.getElementById("bod").selectFirst("p").text());
        assertEquals("Inline external content 6", doc.getElementById("inline1").text());
        assertEquals("\u0126\u0118\u0139\u0139\u0150", doc.getElementById("inline-content").text());
        assertEquals("footer", doc.getElementById("footer").text());
    }

    /**
     * Test included content from output stream and writer on jsp page.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testIncludedContentFromOutputStreamAndWriterOnJspPage() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page7.jsp");
        Document doc = getDocument(rs);
        assertEquals("{inline7} content 7 jsp", rs.getTitle());
        assertEquals("Page 7 jsp content", doc.getElementById("bod").selectFirst("p").text());
        java.util.Iterator<Element> inlineContents = doc.select("#inline-content").iterator();
        assertEquals("This is a servlet using writer to output", inlineContents.next().text());
        assertEquals("This is a servlet using stream to output", inlineContents.next().text());
    }

    /**
     * Note that this fails on Weblogic 7.0 SP4 for the same reason as {@link SimpleDecoratorIT#testStaticPage()}.
     *
     * @throws Exception
     *             the exception
     *
     * @see SimpleDecoratorIT#testStaticPage() for more information
     */
    @Test
    public void testIncludedContentFromOutputStreamAndWriterOnStaticPage() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page7.html");
        assertEquals("{inline7} content 7 static", rs.getTitle());
        assertStringContains("Page 7 static content", rs.getText());
        assertStringContains("This is a servlet using writer to output", rs.getText());
        assertStringContains("This is a servlet using stream to output", rs.getText());
    }

    /**
     * Test page parameters search ancestry instead of parent.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testPageParametersSearchAncestryInsteadOfParent() throws Exception {
        // SIM-119
        WebResponse rs = wc.getResponse(baseUrl + "/inline/page8.jsp");
        assertTrue(rs.getText().indexOf("Inline Title") > 0);
    }

}
