/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meterware.httpunit.WebResponse;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import testsuite.tester.WebTest;

/**
 * The Class ContentLengthIT.
 */
public class ContentLengthIT extends WebTest {

    /**
     * Instantiates a new content length test.
     */
    public ContentLengthIT() {
    }

    /**
     * Test complete content from undecorated page using writer.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testCompleteContentFromUndecoratedPageUsingWriter() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/outputservlet?out=writer");
        assertTrue(rs.getText().trim().endsWith("</html>"), "Document is not complete: " + rs.getText());
    }

    /**
     * Test complete content from undecorated page using stream.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testCompleteContentFromUndecoratedPageUsingStream() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/outputservlet?out=stream");
        assertTrue(rs.getText().trim().endsWith("</html>"), "Document is not complete: " + rs.getText());
    }

    /**
     * Test content matches content length using writer.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentMatchesContentLengthUsingWriter() throws Exception {
        _testContentLength("/outputservlet?out=writer");
    }

    /**
     * Test content matches content length using stream.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentMatchesContentLengthUsingStream() throws Exception {
        _testContentLength("/outputservlet?out=stream");
    }

    /**
     * Test content length.
     *
     * @param url
     *            the url
     *
     * @throws IOException
     *             the io exception
     * @throws SAXException
     *             the sax exception
     */
    private void _testContentLength(String url) throws IOException, SAXException {
        WebResponse rs = wc.getResponse(baseUrl + url);
        final String contentLengthHeader = rs.getHeaderField("Content-length");
        if (contentLengthHeader != null) {
            final String contentLength = String.valueOf(rs.getInputStream().readAllBytes().length);
            assertEquals(contentLengthHeader, contentLength, "Content Length Header was '" + contentLengthHeader
                    + "' but content length was '" + contentLength + "'");
        }
    }

    /**
     * Test internationalization does not trim characters.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testInternationalizationDoesNotTrimCharacters() throws Exception { // SIM-157
        WebResponse rs = wc.getResponse(baseUrl + "/contentlength/page-decorator-none.jsp");
        assertTrue(rs.getText().trim().endsWith("</html>"),
                "Text does not end with '</html>'.  Full text:" + rs.getText());
    }

    /**
     * Test content length set correctly with none decorator.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testContentLengthSetCorrectlyWithNoneDecorator() throws Exception {
        int contentLength = 10;
        WebResponse rs = wc
                .getResponse(baseUrl + "/contentlength/ContentLengthNoDecorator?content-length=" + contentLength);
        String contentLengthHeader = rs.getHeaderField("Content-Length");
        if (contentLengthHeader != null) {
            assertEquals(String.valueOf(contentLength), contentLengthHeader,
                    "Content Length Header should equal " + contentLength);
        }
        assertEquals(contentLength, rs.getText().length(),
                "Content Length should equal " + contentLength + " but was " + rs.getText().length());
    }

    // SIM-217 - test that content length with decorators is set correctly.
    /**
     * Test content length set correctly with simple decorator.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    public void testContentLengthSetCorrectlyWithSimpleDecorator() throws Exception {
        int decoratedContentLen = 10;
        WebResponse rs = wc.getResponse(
                baseUrl + "/contentlength/ContentLengthWithDecorator?content-length=" + decoratedContentLen);

        /*
         * XXX: If the simple decorator is modified the following value will need to be reset. To figure out what the
         * length of the decorator, set the decoratedContentLen to 0 and run the test and use the value that gets spit
         * out.
         */
        assertTrue(rs.getText().length() > decoratedContentLen, "The decorator should add content to the response");
        String contentLengthHeader = rs.getHeaderField("Content-Length");
        if (contentLengthHeader != null) {
            assertEquals(String.valueOf(rs.getText().length()), contentLengthHeader,
                    "Content Length Header should match the decorated response length");
        }
    }

}
