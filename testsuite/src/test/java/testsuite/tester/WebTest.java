/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.tester;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meterware.httpunit.WebConversation;
import com.meterware.httpunit.WebResponse;

import java.io.IOException;
import java.io.StringWriter;
import java.net.URI;
import java.net.URL;

import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.xml.sax.SAXException;

/**
 * Extended JUnit TestCase. Has default constructor (for convenience), a setContext() method called by the suite to set
 * the name of the test, the WebConversation and the Server.
 *
 * @author <a href="mailto:joe@truemesh.com">Joe Walnes</a>
 */
public abstract class WebTest {

    /**
     * The base URL of the server currently being tested against
     */
    protected URL baseUrl;

    /**
     * The WebConversation in use for the session.
     */
    protected WebConversation wc;

    /**
     * Instantiates a new web test.
     */
    public WebTest() {
    }

    /**
     * Set up.
     *
     * @throws Exception
     *             the exception
     */
    @BeforeEach
    protected void setUp() throws Exception {
        baseUrl = URI.create(System.getProperty("testsuite.baseUrl", "http://localhost:9102/sitemesh-testsuite"))
                .toURL();
        wc = new WebConversation();
    }

    /**
     * Convenience method - Use ElectricXML to access the HTML in the response for easy access.
     *
     * @param rs
     *            the rs
     *
     * @return the document
     *
     * @throws IOException
     *             the io exception
     * @throws SAXException
     *             the sax exception
     * @throws TransformerException
     *             the transformer exception
     */
    protected Document getDocument(WebResponse rs) throws IOException, SAXException, TransformerException {
        StringWriter html = new StringWriter();
        TransformerFactory.newInstance().newTransformer().transform(new DOMSource(rs.getDOM()), new StreamResult(html));
        return Jsoup.parse(html.toString());
    }

    /**
     * Assert string contains.
     *
     * @param expected
     *            the expected
     * @param actual
     *            the actual
     */
    protected void assertStringContains(String expected, String actual) {
        assertTrue(actual.indexOf(expected) > -1, "Could not find <" + expected + "> in <" + actual + ">");
    }
}
