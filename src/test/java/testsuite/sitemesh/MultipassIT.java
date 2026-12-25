/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meterware.httpunit.WebResponse;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/**
 * Tests multipass feature of SM.
 */
public class MultipassIT extends WebTest {

    /**
     * Instantiates a new multipass test.
     */
    public MultipassIT() {
    }

    /**
     * Test extracts selected divs from content on second pass.
     *
     * @throws Exception
     *             the exception
     */
    @Test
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

        String text = trimBlankLines(rs.getText());
        return text.replaceFirst("(?s)^\\s*<!--.*?-->\\s*", "").strip();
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
