/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2023-2026 Hazendaz
 * See NOTICE and LICENSE-OpenSymphony for upstream portions.
 */
package testsuite.sitemesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.meterware.httpunit.WebResponse;

import org.junit.jupiter.api.Test;

import testsuite.tester.WebTest;

/** Exercises response resets through the SiteMesh filter. */
public class ResponseResetIT extends WebTest {

    /** Creates a response reset integration test. */
    public ResponseResetIT() {
    }

    /**
     * Checks that a full reset removes the old header and permits binary output.
     *
     * @throws Exception
     *             if response processing fails
     */
    @Test
    public void resetClearsHeadersAndAllowsSwitchingToStream() throws Exception {
        WebResponse response = wc.getResponse(baseUrl + "/outputservlet?reset=full&out=stream");
        assertNull(response.getHeaderField("X-Before-Reset"));
        assertFalse(response.getText().contains("discarded"));
        assertTrue(response.getText().contains("This is a servlet using stream"));
    }

    /**
     * Checks that a body reset retains headers and sends only the replacement text.
     *
     * @throws Exception
     *             if response processing fails
     */
    @Test
    public void resetBufferPreservesHeadersAndReplacesBody() throws Exception {
        WebResponse response = wc.getResponse(baseUrl + "/outputservlet?reset=buffer&out=writer");
        assertEquals("present", response.getHeaderField("X-Before-Reset"));
        assertFalse(response.getText().contains("discarded"));
        assertTrue(response.getText().contains("This is a servlet using writer"));
    }
}
