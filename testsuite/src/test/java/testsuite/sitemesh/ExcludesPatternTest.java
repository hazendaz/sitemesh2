/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meterware.httpunit.WebResponse;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXException;

import testsuite.tester.WebTest;

/**
 * The Class ExcludesPatternTest.
 *
 * @author <a href="mailto:joe@truemesh.com">Joe Walnes</a>
 */
public class ExcludesPatternTest extends WebTest {

    /**
     * Instantiates a new excludes pattern test.
     */
    public ExcludesPatternTest() {
    }

    /**
     * Test exclude pattern.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testExcludePattern() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/exclude.jsp");
        assertNotDecorated(rs);

        rs = wc.getResponse(baseUrl + "/simple/exclude/page1.jsp");
        assertNotDecorated(rs);
    }

    /**
     * Test exclude is based on servlet path.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testExcludeIsBasedOnServletPath() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/exclude-partial/excluded");
        assertNotDecorated(rs);

        rs = wc.getResponse(baseUrl + "/simple/exclude-partial/notexcluded");
        assertIsDecorated(rs);
    }

    /**
     * Test exclude takes into account query string.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testExcludeTakesIntoAccountQueryString() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/simple/exclude-partial/?EXCLUDED");
        assertNotDecorated(rs);

        rs = wc.getResponse(baseUrl + "/simple/exclude-partial/?NOTEXCLUDED");
        assertIsDecorated(rs);
    }

    /**
     * Assert is decorated.
     *
     * @param rs
     *            the rs
     *
     * @throws SAXException
     *             the sax exception
     */
    private void assertIsDecorated(WebResponse rs) throws SAXException {
        assertTrue(rs.getTitle().startsWith("[::"), "pattern should have been matched by <exclude> tag");
    }

    /**
     * Assert not decorated.
     *
     * @param rs
     *            the rs
     *
     * @throws SAXException
     *             the sax exception
     */
    private void assertNotDecorated(WebResponse rs) throws SAXException {
        assertFalse(rs.getTitle().startsWith("[::"), "pattern should NOT have been matched by <exclude> tag");
    }
}
