/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2011-2026 Hazendaz
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meterware.httpunit.WebResponse;

import java.util.regex.Pattern;

import testsuite.tester.WebTest;

/**
 * Tests multipass feature of SM.
 *
 * @author <a href="mailto:joe@truemesh.com">Joe Walnes</a>
 */
public class MultipassTest extends WebTest {

    /**
     * Instantiates a new multipass test.
     */
    public MultipassTest() {
    }

    /**
     * Test extracts selected divs from content on second pass.
     *
     * @throws Exception
     *             the exception
     */
    public void testExtractsSelectedDivsFromContentOnSecondPass() throws Exception {
        String expected = get(baseUrl + "/multipass/expected-result.html");
        String actual = get(baseUrl + "/multipass/content.html");
        assertEquals(expected, actual);
    }

    /**
     * Get.
     *
     * @param path
     *            the path
     *
     * @return the string
     *
     * @throws Exception
     *             the exception
     */
    private String get(String path) throws Exception {
        WebResponse rs = wc.getResponse(path);
        assertEquals(200, rs.getResponseCode());
        return trimBlankLines(rs.getText());
    }

    /**
     * Trim blank lines.
     *
     * @param text
     *            the text
     *
     * @return the string
     */
    private String trimBlankLines(String text) {
        Pattern pattern = Pattern.compile("^[ \\t]*$", Pattern.MULTILINE);
        return pattern.matcher(text).replaceAll("");
    }
}
