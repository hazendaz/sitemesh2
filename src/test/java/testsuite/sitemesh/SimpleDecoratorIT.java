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
 * The Class SimpleDecoratorIT.
 */
public class SimpleDecoratorIT extends WebTest {

    /**
     * Instantiates a new simple decorator test.
     */
    public SimpleDecoratorIT() {
    }

    /**
     * Test complete html page.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testCompleteHtmlPage() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page1.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: Simple page1 ::]", rs.getTitle());
        assertEquals("Hello world 1", doc.getElementById("p1").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Simple page1", doc.getElementById("header").text());
    }

    /**
     * Test html with title and body contents only.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testHtmlWithTitleAndBodyContentsOnly() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page2.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: Simple page2 ::]", rs.getTitle());
        assertEquals("Hello world 2", doc.getElementById("p2").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Simple page2", doc.getElementById("header").text());
    }

    /**
     * Test html with body contents only.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testHtmlWithBodyContentsOnly() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page3.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: MySite ::]", rs.getTitle());
        assertEquals("Hello world 3", doc.getElementById("mainbody").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("MySite", doc.getElementById("header").text());
    }

    /**
     * Internationalisation Test - using inline declaration of the page's encoding
     *
     * @throws Exception
     *             if the request fails
     */
    @Test
    public void testDocumentWithInternationalizedCharactersUsingInlineEncodingDeclaration() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page4.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: MySite ::]", rs.getTitle());
        assertEquals("\u0126\u0118\u0139\u0139\u0150 world 4", doc.getElementById("mainbody").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("MySite", doc.getElementById("header").text());
    }

    /**
     * Internationalisation Test - using the encoding filter to specify the encoding.
     * <p>
     * If this test fails, but {@link #testDocumentWithInternationalizedCharactersUsingInlineEncodingDeclaration()}
     * works then you can still use your i18n'd application with sitemesh, but you need to specify the encoding in each
     * page
     *
     * @throws Exception
     *             if the request fails
     */
    @Test
    public void testDocumentWithInternationalizedCharactersUsingEncodingFilter() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page5.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: MySite ::]", rs.getTitle());
        assertEquals("\u0126\u0118\u0139\u0139\u0150 world 5", doc.getElementById("mainbody").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("MySite", doc.getElementById("header").text());
    }

    // Test to prove SIM-149 (ignore directories when using the FileDecoratorMapper)
    /**
     * Test file decorator mapper excludes directories.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testFileDecoratorMapperExcludesDirectories() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/page6.jsp");
        Document doc = getDocument(rs);
        assertEquals("[:: Simple page6 ::]", rs.getTitle());
        assertEquals("Hello world 6", doc.getElementById("p1").text());
        assertEquals("footer", doc.getElementById("footer").text());
        assertEquals("Simple page6", doc.getElementById("header").text());
    }

    /**
     * Tomcat 5 has problems serving static pages through sitemesh. See SIM-74 and SIM-82. This test case is to
     * demonstrate this problem.
     * <p>
     * Note that this fails on Weblogic 7.0 SP4, as response.setContentType() is never called, even though the content
     * type is set by the server correctly to be text/html. If you need this functionality, you may be able to get
     * around the problem by using a filter yourself to manually set the content type for '*.html' files.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testStaticPage() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/static.html");
        assertEquals("[:: Simple page ::]", rs.getTitle());
        assertStringContains("Hello world", rs.getText());
        assertStringContains("footer", rs.getText());
        assertStringContains("Simple page", rs.getText());
    }

    /**
     * Test content type set correctly.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentTypeSetCorrectly() throws Exception {
        WebResponse rs = wc
                .getResponse(baseUrl + "/simple/DifferentWaysOfSpecifyingContentType?approach=setContentType");
        assertEquals("[:: content-type ::]", rs.getTitle());
    }

    /**
     * Test content type set using add header.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentTypeSetUsingAddHeader() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/DifferentWaysOfSpecifyingContentType?approach=addHeader");
        assertEquals("[:: content-type ::]", rs.getTitle());
    }

    /**
     * Test content type set using set header.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentTypeSetUsingSetHeader() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/DifferentWaysOfSpecifyingContentType?approach=setHeader");
        assertEquals("[:: content-type ::]", rs.getTitle());
    }

    /**
     * Test content type set multiple times.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentTypeSetMultipleTimes() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/multiple-set-content-type.jsp");
        assertStringContains("END", rs.getText());
        assertStringContains("MIDDLE", rs.getText());
        assertStringContains("START", rs.getText());
    }

    // Test that proves SIM-168 (error pages not decorated correctly)
    /**
     * Test error page decorated correctly.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testErrorPageDecoratedCorrectly() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/basic/error-exception.jsp");
        assertEquals("[:: An error has occurred ::]", rs.getTitle());
    }

}
