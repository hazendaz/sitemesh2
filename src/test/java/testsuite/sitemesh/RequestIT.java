/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.meterware.httpunit.WebResponse;

import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/**
 * The Class RequestIT.
 */
public class RequestIT extends WebTest {

    /**
     * Instantiates a new request test.
     */
    public RequestIT() {
    }

    /**
     * Test current request.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testCurrentRequest() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/request/default.jsp?x=y");
        assertEquals(200, rs.getResponseCode());
        Properties properties = getProperties(rs.getText());
        assertStringContains("/request/default.jsp|x=y", properties.getProperty("default.jsp, request"));
        assertStringContains("/request/default.jsp|x=y", properties.getProperty("decorator-main.jsp, request"));
        assertStringContains("/request/default.jsp|x=y", properties.getProperty("decorator-panel.jsp, request"));
        assertStringContains("/request/default.jsp|x=y", properties.getProperty("inline.jsp, request"));
    }

    /**
     * Test page request.
     *
     * @throws Exception
     *             the exception
     */
    @Test

    public void testPageRequest() throws Exception {
        WebResponse rs = wc.getResponse(baseUrl + "/request/default.jsp?x=y");
        assertEquals(200, rs.getResponseCode());
        Properties properties = getProperties(rs.getText());
        assertStringContains("/request/default.jsp|x=y",
                properties.getProperty("decorator-main.jsp, page.request before applyDecorator"));
        assertStringContains("/request/default.jsp|x=y",
                properties.getProperty("decorator-main.jsp, page.request after applyDecorator"));
        assertStringContains("/request/default.jsp|x=y", properties.getProperty("decorator-panel.jsp, page.request"));
    }

    /**
     * Get properties.
     *
     * @param page
     *            the page
     *
     * @return the properties
     */
    private Properties getProperties(String page) {
        Properties result = new Properties();
        Matcher matcher = Pattern.compile("^(.*):(.*)$", Pattern.MULTILINE).matcher(page);
        while (matcher.find()) {
            result.setProperty(matcher.group(1).trim(), matcher.group(2).trim());
        }
        return result;
    }

}
